package com.vedic.clock.ui.components

import android.content.Context
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.vedic.clock.data.Nakshatras
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.cos
import kotlin.math.sin

/**
 * TIER 3: a genuine 3D scene — a rotating wireframe celestial sphere with
 * the 27 Nakshatras plotted as points around its equator band, the current
 * Nakshatra highlighted, and the Moon's sidereal longitude marked. Drawn
 * with raw OpenGL ES 2.0 (no external 3D engine dependency), auto-rotating
 * and drag-to-orbit.
 */
@Composable
fun CelestialSphere3D(
    currentNakshatraIndex: Int,
    moonDegreeInWheel: Double,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val renderer = remember(currentNakshatraIndex, moonDegreeInWheel) {
        CelestialSphereRenderer(currentNakshatraIndex, moonDegreeInWheel)
    }

    AndroidView(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .pointerInput(renderer) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    renderer.userYaw += dragAmount.x * 0.4f
                    renderer.userPitch = (renderer.userPitch - dragAmount.y * 0.4f).coerceIn(-80f, 80f)
                }
            },
        factory = { ctx -> buildGlSurfaceView(ctx, renderer) },
        update = {
            renderer.currentNakshatraIndex = currentNakshatraIndex
            renderer.moonDegree = moonDegreeInWheel
        }
    )
}

private fun buildGlSurfaceView(context: Context, renderer: CelestialSphereRenderer): GLSurfaceView =
    GLSurfaceView(context).apply {
        setEGLContextClientVersion(2)
        setEGLConfigChooser(8, 8, 8, 8, 16, 0)
        setRenderer(renderer)
        renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
    }

private class CelestialSphereRenderer(
    var currentNakshatraIndex: Int,
    var moonDegree: Double
) : GLSurfaceView.Renderer {

    @Volatile var userYaw: Float = 0f
    @Volatile var userPitch: Float = 0f
    private var autoRotate: Float = 0f

    private val mvpMatrix = FloatArray(16)
    private val projectionMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val modelMatrix = FloatArray(16)

    private var program = 0
    private var aPositionHandle = 0
    private var uMvpHandle = 0
    private var uColorHandle = 0
    private var uPointSizeHandle = 0

    private lateinit var latitudeLinesBuffer: FloatBuffer
    private var latitudeLinesVertexCount = 0
    private lateinit var meridianLinesBuffer: FloatBuffer
    private var meridianLinesVertexCount = 0
    private lateinit var nakshatraPointsBuffer: FloatBuffer

    private val vertexShaderCode = """
        uniform mat4 uMvp;
        attribute vec4 aPosition;
        uniform float uPointSize;
        void main() {
            gl_Position = uMvp * aPosition;
            gl_PointSize = uPointSize;
        }
    """.trimIndent()

    private val fragmentShaderCode = """
        precision mediump float;
        uniform vec4 uColor;
        void main() {
            gl_FragColor = uColor;
        }
    """.trimIndent()

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.039f, 0.055f, 0.153f, 1f) // BackgroundNavy
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)

        val vertexShader = compileShader(GLES20.GL_VERTEX_SHADER, vertexShaderCode)
        val fragmentShader = compileShader(GLES20.GL_FRAGMENT_SHADER, fragmentShaderCode)
        program = GLES20.glCreateProgram().also {
            GLES20.glAttachShader(it, vertexShader)
            GLES20.glAttachShader(it, fragmentShader)
            GLES20.glLinkProgram(it)
        }
        aPositionHandle = GLES20.glGetAttribLocation(program, "aPosition")
        uMvpHandle = GLES20.glGetUniformLocation(program, "uMvp")
        uColorHandle = GLES20.glGetUniformLocation(program, "uColor")
        uPointSizeHandle = GLES20.glGetUniformLocation(program, "uPointSize")

        buildSphereGeometry()
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        val aspect = width.toFloat() / height.toFloat().coerceAtLeast(1f)
        Matrix.perspectiveM(projectionMatrix, 0, 45f, aspect, 0.5f, 10f)
    }

    override fun onDrawFrame(gl: GL10?) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        GLES20.glUseProgram(program)

        autoRotate += 0.15f // slow continuous rotation — real time doesn't stop

        Matrix.setLookAtM(viewMatrix, 0, 0f, 0f, 3.2f, 0f, 0f, 0f, 0f, 1f, 0f)
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.rotateM(modelMatrix, 0, userPitch, 1f, 0f, 0f)
        Matrix.rotateM(modelMatrix, 0, autoRotate + userYaw, 0f, 1f, 0f)

        val vpMatrix = FloatArray(16)
        Matrix.multiplyMM(vpMatrix, 0, projectionMatrix, 0, viewMatrix, 0)
        Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)

        GLES20.glUniformMatrix4fv(uMvpHandle, 1, false, mvpMatrix, 0)

        // Latitude/meridian wireframe — the "sphere"
        drawLines(latitudeLinesBuffer, latitudeLinesVertexCount, 0.3f, 0.85f, 0.77f, 0.35f)
        drawLines(meridianLinesBuffer, meridianLinesVertexCount, 0.3f, 0.85f, 0.77f, 0.20f)

        // 27 Nakshatra points around the equatorial band
        drawNakshatraPoints()

        // Moon marker
        drawMoonPoint()
    }

    private fun drawLines(buffer: FloatBuffer, vertexCount: Int, r: Float, g: Float, b: Float, a: Float) {
        buffer.position(0)
        GLES20.glEnableVertexAttribArray(aPositionHandle)
        GLES20.glVertexAttribPointer(aPositionHandle, 3, GLES20.GL_FLOAT, false, 0, buffer)
        GLES20.glUniform4f(uColorHandle, r, g, b, a)
        GLES20.glUniform1f(uPointSizeHandle, 1f)
        GLES20.glDrawArrays(GLES20.GL_LINES, 0, vertexCount)
        GLES20.glDisableVertexAttribArray(aPositionHandle)
    }

    private fun drawNakshatraPoints() {
        nakshatraPointsBuffer.position(0)
        GLES20.glEnableVertexAttribArray(aPositionHandle)
        GLES20.glVertexAttribPointer(aPositionHandle, 3, GLES20.GL_FLOAT, false, 0, nakshatraPointsBuffer)

        // Draw all 27 as gold points
        GLES20.glUniform4f(uColorHandle, 1f, 0.843f, 0f, 0.85f) // PrimaryGold
        GLES20.glUniform1f(uPointSizeHandle, 10f)
        GLES20.glDrawArrays(GLES20.GL_POINTS, 0, 27)

        // Re-draw the current one larger, in the highlight color
        val single = FloatArray(3)
        nakshatraPointsBuffer.position(currentNakshatraIndex * 3)
        nakshatraPointsBuffer.get(single)
        val highlightBuffer = ByteBuffer.allocateDirect(12).order(ByteOrder.nativeOrder()).asFloatBuffer()
        highlightBuffer.put(single).position(0)
        GLES20.glVertexAttribPointer(aPositionHandle, 3, GLES20.GL_FLOAT, false, 0, highlightBuffer)
        GLES20.glUniform4f(uColorHandle, 1f, 0.32f, 0.32f, 1f) // NakshatraHighlight
        GLES20.glUniform1f(uPointSizeHandle, 22f)
        GLES20.glDrawArrays(GLES20.GL_POINTS, 0, 1)

        GLES20.glDisableVertexAttribArray(aPositionHandle)
    }

    private fun drawMoonPoint() {
        val rad = Math.toRadians(moonDegree - 90.0)
        val radius = 1f
        val x = (radius * cos(rad)).toFloat()
        val z = (radius * sin(rad)).toFloat()
        val buf = ByteBuffer.allocateDirect(12).order(ByteOrder.nativeOrder()).asFloatBuffer()
        buf.put(floatArrayOf(x, 0f, z)).position(0)

        GLES20.glEnableVertexAttribArray(aPositionHandle)
        GLES20.glVertexAttribPointer(aPositionHandle, 3, GLES20.GL_FLOAT, false, 0, buf)
        GLES20.glUniform4f(uColorHandle, 0.306f, 0.804f, 0.769f, 1f) // AccentCyan
        GLES20.glUniform1f(uPointSizeHandle, 18f)
        GLES20.glDrawArrays(GLES20.GL_POINTS, 0, 1)
        GLES20.glDisableVertexAttribArray(aPositionHandle)
    }

    /** Builds a lat/long wireframe sphere plus the 27 equally-spaced Nakshatra points. */
    private fun buildSphereGeometry() {
        val radius = 1f
        val latSegments = 8
        val lonSegments = 24

        val latLines = ArrayList<Float>()
        for (lat in 1 until latSegments) {
            val theta = Math.PI * lat / latSegments
            val y = (radius * cos(theta)).toFloat()
            val r = (radius * sin(theta)).toFloat()
            for (lon in 0 until lonSegments) {
                val a1 = 2 * Math.PI * lon / lonSegments
                val a2 = 2 * Math.PI * (lon + 1) / lonSegments
                latLines.add((r * cos(a1)).toFloat()); latLines.add(y); latLines.add((r * sin(a1)).toFloat())
                latLines.add((r * cos(a2)).toFloat()); latLines.add(y); latLines.add((r * sin(a2)).toFloat())
            }
        }
        latitudeLinesBuffer = toFloatBuffer(latLines)
        latitudeLinesVertexCount = latLines.size / 3

        val meridians = ArrayList<Float>()
        val meridianCount = 12
        for (m in 0 until meridianCount) {
            val phi = 2 * Math.PI * m / meridianCount
            for (lat in 0 until latSegments) {
                val theta1 = Math.PI * lat / latSegments
                val theta2 = Math.PI * (lat + 1) / latSegments
                val y1 = (radius * cos(theta1)).toFloat(); val r1 = (radius * sin(theta1)).toFloat()
                val y2 = (radius * cos(theta2)).toFloat(); val r2 = (radius * sin(theta2)).toFloat()
                meridians.add((r1 * cos(phi)).toFloat()); meridians.add(y1); meridians.add((r1 * sin(phi)).toFloat())
                meridians.add((r2 * cos(phi)).toFloat()); meridians.add(y2); meridians.add((r2 * sin(phi)).toFloat())
            }
        }
        meridianLinesBuffer = toFloatBuffer(meridians)
        meridianLinesVertexCount = meridians.size / 3

        val points = ArrayList<Float>()
        for (i in 0 until 27) {
            val angle = Math.toRadians(i * Nakshatras.SPAN_DEGREES - 90.0)
            points.add((radius * cos(angle)).toFloat())
            points.add(0f)
            points.add((radius * sin(angle)).toFloat())
        }
        nakshatraPointsBuffer = toFloatBuffer(points)
    }

    private fun toFloatBuffer(values: List<Float>): FloatBuffer =
        ByteBuffer.allocateDirect(values.size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer().apply {
            put(values.toFloatArray())
            position(0)
        }

    private fun compileShader(type: Int, code: String): Int =
        GLES20.glCreateShader(type).also {
            GLES20.glShaderSource(it, code)
            GLES20.glCompileShader(it)
        }
}
