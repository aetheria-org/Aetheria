package io.hamlook.aetheria.features.profile.impl.collection;

import io.hamlook.aetheria.Aetheria;
import io.hamlook.aetheria.features.profile.ProfileModule;
import io.hamlook.aetheria.utils.*;
import io.hamlook.aetheria.utils.compat.DyeCompat;
import io.hamlook.aetheria.utils.compat.TextCompat;
import io.hamlook.aetheria.utils.item.ItemUtils;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.ContainerChest;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import java.util.*;

public class CollectionModule extends ProfileModule {

    public HashMap<Collection,CollectionData> collData = new HashMap<>();

    public enum Collection {
        FARMING,MINING,COMBAT,FORAGING,FISHING,BOSS,UNKNOWN
        ;

        public static Collection getCollection(String name){
            for(Collection col : values()){
                if(col.name().equalsIgnoreCase(name)) return col;
            }
            return UNKNOWN;
        }
    }

    public CollectionModule() {
        super("Player Collection", "collections");
    }
    private static final String[] titles = new String[]{"Farming Collection","Mining Collection","Combat Collection",
            "Foraging Collection","Fishing Collection","Boss Collection"};

    @Override
    public boolean shouldParseGUI(GuiContainer container) {
        String title = ContainerUtils.getContainerName(container);
        return Arrays.asList(titles).contains(title);
    }

    @Override
    public void parse(GuiContainer container) throws Exception {
        if(!shouldParseGUI(container)) return;
        ContainerChest chest = ContainerUtils.getOpenChest(container);
        String title = getNullSafe(ContainerUtils.getTitle(chest),"unknown");
        Collection coll = getCollection(title);
        List<CollectionData.CollData> colData = new ArrayList<>();

        for(int i = 0; i < getNullSafe(chest.getLowerChestInventory().getSizeInventory(),0); i++){
            Slot s = chest.getSlot(i);
            if(s == null || !s.getHasStack() || s.getStack() == null) continue;
            ItemStack stack = s.getStack();

            // Check if Item is a Valid Collection Item
            if(!ItemUtils.isSkyblockItem(stack)) continue;
            String displayName = ColorUtils.stripColor(TextCompat.getUnformattedText(stack.getDisplayName())).trim();
            if(displayName.isEmpty() || displayName.equals(title) ) continue;

            // Parse Collection Level & Item Name
            Aetheria.logger.info("Item Name: " + displayName);
            int level = 0;
            try{
                level = RomanNumeralParser.parse(displayName.substring(displayName.lastIndexOf(' ')).trim());
            }catch (IllegalArgumentException e){
                level = Integer.parseInt(displayName.substring(displayName.lastIndexOf(' ')).trim());
            } catch (Exception e) {
                Aetheria.logger.warning("Error parsing Item Level: " + displayName);
            }
            String itemName = displayName.substring(0,displayName.lastIndexOf(" ")).trim();

            // Case 1: Return Early if Collection is Locked
            if(DyeCompat.Companion.isDye(stack, DyeCompat.ANY) && level == 0){
                Aetheria.logger.info("Added Collection as Locked for Item: " + itemName);
                colData.add(new CollectionData.CollData(itemName,0,-1,-1));
                continue;
            }

            // Get Lore & Check for Max & Co-Op conditions
            List<String> lore = ItemUtils.getLoreLinesWithoutColor(stack);
            List<String> loreColored = ItemUtils.getLoreLines(stack);
            boolean maxLevel = true;
            boolean coop = false;
            if(lore.contains("Rewards:")) maxLevel = false;
            if(lore.contains("Co-op Contributions:")) coop = true;
            Aetheria.logger.info("Max Level: " + maxLevel + " | CO-OP: " + coop);

            // Case 2/3: Parse differently when Collection is Maxed
            if(maxLevel){
                // Case 2: Parse if Collection is of a CO-OP
                if(coop) {
                    int startIndex = lore.indexOf("Co-op Contributions:");
                    long prog = 0;
                    for (int j = startIndex+1; j < lore.size(); j++) {
                        if (lore.get(j).trim().isEmpty()) break;
                        String num = lore.get(j).split(":")[1].trim();
                        long curProg = Utils.parseRawNumber(num);
                        Aetheria.logger.info("Prog to Add: " + curProg);
                        prog += curProg;
                    }
                    if (prog > 0) {
                        Aetheria.logger.info("Added Collection as COOP(Maxed) for Item: " + itemName);
                        colData.add(new CollectionData.CollData(itemName, level, prog, 0));
                    }
                    continue;
                }
                //Case 3: Parse if Collection is of a Solo Player
                //TODO: Parse
            }

            //Case 4: Prase from Progress bar if Collection is not Maxed
            for(String l : lore){
                String line = loreColored.get(lore.indexOf(l));
                if(line.contains("§m") && l.contains(" ") & l.contains("/")){
                    l = l.trim();
                    try{
                        long curProgress = Utils.parseRawNumber(l.split("/")[1].trim());
                        long reqProgress = Utils.parseRawNumber(l.split("/")[0].trim());
                        Aetheria.logger.info("Added Collection as UnMaxed for Item: " + itemName);
                        colData.add(new CollectionData.CollData(itemName, level, reqProgress, curProgress));
                        break;
                    } catch (NumberFormatException e) {
                        Aetheria.logger.warning("Could not Parse int for Collection");
                    }
                }
            }
        }
        collData.put(coll,new CollectionData(colData,coll));

    }

    public Collection getCollection(String title) {
        return Collection.getCollection(title.replace("Collection","").trim());
    }

    @Override
    public void logSaved() {
        for(Map.Entry<Collection,CollectionData> entry : collData.entrySet()){
            Aetheria.logger.info("[Collection:"+entry.getKey() + "] " + GsonManager.GSON.toJson(entry.getValue()));
        }
    }
}
