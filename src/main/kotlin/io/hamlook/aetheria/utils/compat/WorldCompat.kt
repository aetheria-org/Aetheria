package io.hamlook.aetheria.utils.compat

import net.minecraft.client.multiplayer.WorldClient
import net.minecraft.entity.Entity
import net.minecraft.entity.player.EntityPlayer

object WorldCompat {

    @JvmStatic
    fun getLoadedPlayers(world: WorldClient): List<EntityPlayer> =
        //#if MC < 1.14
        world.playerEntities
        //#else
        //$$ world.players
        //#endif

    @JvmStatic
    fun getAllEntities(world: WorldClient): List<Entity> =
        //#if MC < 1.14
        world.loadedEntityList
        //#else
        //$$ world.entities.toList()
        //#endif

    @JvmStatic
    fun getTotalWorldTime(world: WorldClient): Long =
        //#if MC < 1.14
        world.getTotalWorldTime()
        //#else
        //$$ world.getTime()
        //#endif

    @JvmStatic
    fun getTopY(world: WorldClient): Int =
        //#if MC < 1.21
        world.getHeight()
        //#else
        //$$ world.getHeight() + world.getBottomY()
        //#endif

    @JvmStatic
    fun getPlayerByName(world: WorldClient, username: String): EntityPlayer? =
        //#if MC < 1.16
        world.getPlayerEntityByName(username)
        //#else
        //$$ getLoadedPlayers(world).firstOrNull { TextCompat.plainString(it.name) == username }
        //#endif
}
