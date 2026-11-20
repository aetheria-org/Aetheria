package io.hamlook.aetheria.features.profile.impl.skills;

import io.hamlook.aetheria.Aetheria;
import io.hamlook.aetheria.features.profile.ProfileModule;
import io.hamlook.aetheria.utils.ContainerUtils;
import io.hamlook.aetheria.utils.GsonManager;
import io.hamlook.aetheria.utils.data.SkillApi;
import io.hamlook.aetheria.utils.item.ItemUtils;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.ContainerChest;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SkillModule extends ProfileModule {

    public static enum Skill {

        FARMING(19),
        MINING(20),
        COMBAT(21),
        FORAGING(22),
        FISHING(23),
        ENCHANTING(24),
        ALCHEMY(25),
        RUNECRAFTING(29),
        SOCIAL(30),
        CARPENTRY(31),
        TAMING(33);

        public final int slot;

        Skill(int slot){
            this.slot = slot;
        }

    }

    private static final int AVERAGE_SKILL_SLOT = 4;

    public HashMap<Skill, SkillData> skills = new HashMap<>();
    public float averageSkillLvl;

    public SkillModule() {
        super("Player Skills", "skills");
    }

    @Override
    public boolean shouldParseGUI(GuiContainer container) {
        return "Your Skills".equals(ContainerUtils.getContainerName(container));
    }

    @Override
    public void parse(GuiContainer container) {
        ContainerChest chest = ContainerUtils.getOpenChest(container);
        if (chest == null) return;

        for (Skill skill : Skill.values()) {
            ItemStack stack = stackAt(chest, skill.slot);
            if (stack == null) {
                Aetheria.logger.warning("No skill item in slot " + skill.slot + " for " + skill.name());
                continue;
            }
            List<String> lore = ItemUtils.getLoreLinesWithoutColor(stack);
            skills.put(skill, new SkillData(
                    SkillApi.currentXp(lore),
                    SkillApi.requiredXp(lore),
                    SkillApi.rawLevel(lore)));
        }

        ItemStack averageStack = stackAt(chest, AVERAGE_SKILL_SLOT);
        if (averageStack == null) return;
        averageSkillLvl = SkillApi.average(ItemUtils.getLoreLinesWithoutColor(averageStack));
    }

    private static ItemStack stackAt(ContainerChest chest, int index) {
        Slot slot = chest.getSlot(index);
        if (slot == null || !slot.getHasStack()) return null;
        ItemStack stack = slot.getStack();
        return stack == null || stack.getItem() == null ? null : stack;
    }

    @Override
    public void logSaved() {
        for(Map.Entry<Skill, SkillData> entry : skills.entrySet()){
            Aetheria.logger.info("[Skill:"+entry.getKey() + "] " + GsonManager.GSON.toJson(entry.getValue()));
        }
    }
}
