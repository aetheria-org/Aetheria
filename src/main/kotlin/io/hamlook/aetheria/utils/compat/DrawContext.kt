package io.hamlook.aetheria.utils.compat

//#if MC < 1.21
import net.minecraft.client.gui.FontRenderer
import net.minecraft.client.gui.GuiScreen
import net.minecraft.item.ItemStack
import org.lwjgl.opengl.GL11
import java.util.ArrayDeque

class DrawContext {

    private val _matrices = MatrixStack()
    val matrices: MatrixStack get() = _matrices
    private val scissorStack = ArrayDeque<IntArray>()

    fun drawText(
        fr: FontRenderer,
        text: String,
        x: Int,
        y: Int,
        color: Int,
        shadow: Boolean
    ): Int {
        return fr.drawString(text, x.toFloat(), y.toFloat(), color, shadow)
    }

    fun getStringWidth(fr: FontRenderer, text: String): Int =
        fr.getStringWidth(text)

    fun drawItem(item: ItemStack, x: Int, y: Int) {
        MinecraftCompat.getMinecraft().renderItem.renderItemIntoGUI(item, x, y)
    }

    fun drawItemInSlot(fr: FontRenderer, item: ItemStack, x: Int, y: Int) {
        MinecraftCompat.getMinecraft().renderItem.renderItemOverlayIntoGUI(fr, item, x, y, null)
    }

    fun fill(left: Int, top: Int, right: Int, bottom: Int, color: Int) {
        GuiScreen.drawRect(left, top, right, bottom, color)
    }

    fun enableScissor(x: Int, y: Int, width: Int, height: Int) {
        val parent = scissorStack.peekLast()
        val x0 = if (parent == null) x else maxOf(x, parent[0])
        val y0 = if (parent == null) y else maxOf(y, parent[1])
        val x1 = if (parent == null) x + width else minOf(x + width, parent[0] + parent[2])
        val y1 = if (parent == null) y + height else minOf(y + height, parent[1] + parent[3])
        scissorStack.addLast(intArrayOf(x0, y0, maxOf(0, x1 - x0), maxOf(0, y1 - y0)))
        applyScissor()
    }

    fun disableScissor() {
        if (scissorStack.isEmpty()) return
        scissorStack.removeLast()
        if (scissorStack.isEmpty()) GL11.glDisable(GL11.GL_SCISSOR_TEST)
        else applyScissor()
    }

    private fun applyScissor() {
        val rect = scissorStack.peekLast() ?: return
        GL11.glEnable(GL11.GL_SCISSOR_TEST)
        val factor = GuiScreenUtils.getScaleFactor()
        val displayHeight = GuiScreenUtils.getDisplayHeight()
        GL11.glScissor(rect[0] * factor, displayHeight - (rect[1] + rect[3]) * factor,
                rect[2] * factor, rect[3] * factor)
    }
}
//#else
//$$ import net.minecraft.client.font.TextRenderer
//$$ import net.minecraft.client.gui.DrawContext as VanillaDrawContext
//$$ import net.minecraft.item.ItemStack
//$$
//$$ class DrawContext(private val vanilla: VanillaDrawContext) {
//$$
//$$     val matrices get() = vanilla.matrices
//$$
//$$     val vertexConsumers get() = vanilla.vertexConsumers
//$$
//$$     fun drawText(fr: TextRenderer, text: String, x: Int, y: Int, color: Int, shadow: Boolean) {
//$$         vanilla.drawText(fr, text, x, y, color, shadow)
//$$     }
//$$
//$$     fun getStringWidth(fr: TextRenderer, text: String): Int = fr.getWidth(text)
//$$
    //$$     fun drawItem(item: ItemStack, x: Int, y: Int) {
    //$$         vanilla.drawItem(item, x, y)
    //$$     }
    //$$
    //$$     fun drawItemInSlot(fr: TextRenderer, item: ItemStack, x: Int, y: Int) {
    //$$         vanilla.drawItemInSlot(fr, item, x, y)
    //$$     }
//$$
//$$     fun fill(left: Int, top: Int, right: Int, bottom: Int, color: Int) {
//$$         vanilla.fill(left, top, right, bottom, color)
//$$     }
//$$
//$$     fun enableScissor(x: Int, y: Int, width: Int, height: Int) {
//$$         vanilla.enableScissor(x, y, x + width, y + height)
//$$     }
//$$
//$$     fun disableScissor() {
//$$         vanilla.disableScissor()
//$$     }
//$$ }
//#endif
