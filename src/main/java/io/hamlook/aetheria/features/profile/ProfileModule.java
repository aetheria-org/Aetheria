package io.hamlook.aetheria.features.profile;

import io.hamlook.aetheria.Aetheria;
import net.minecraft.client.gui.inventory.GuiContainer;


public abstract class ProfileModule {

    public String moduleName,moduleID;

    public ProfileModule(String moduleName, String moduleID) {
        this.moduleName = moduleName;
        this.moduleID = moduleID;
    }


    public abstract void parse(GuiContainer container) throws Exception;

    public abstract boolean shouldParseGUI(GuiContainer container);

    public void logSaved(){
        Aetheria.logger.info("["+this.getClass().getSimpleName() + "] Did not save anything");
    }

    public <T> T getNullSafe(T input,T defaultValue){
        return input != null ? input : defaultValue;
    }
}
