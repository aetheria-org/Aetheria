// SPDX-License-Identifier: LGPL-3.0-only
// Derived from MoulConfig (https://github.com/NotEnoughUpdates/MoulConfig)

package io.hamlook.aetheria.core.moulconfig.gui.config;

import com.google.common.collect.Lists;
import io.hamlook.aetheria.Aetheria;
import io.hamlook.aetheria.ThemeContext;
import io.hamlook.aetheria.core.moulconfig.editors.GuiOptionEditor;
import io.hamlook.aetheria.core.moulconfig.editors.GuiOptionEditorAccordion;
import io.hamlook.aetheria.core.moulconfig.gui.GlScissorStack;
import io.hamlook.aetheria.core.moulconfig.gui.GuiElement;
import io.hamlook.aetheria.core.moulconfig.gui.GuiElementTextField;
import io.hamlook.aetheria.repo.RepoLinks;
import io.hamlook.aetheria.utils.KeybindHelper;
import io.hamlook.aetheria.utils.LerpUtils;
import io.hamlook.aetheria.utils.LerpUtils.LerpingInteger;
import io.hamlook.aetheria.utils.StringUtils;
import io.hamlook.aetheria.utils.UrlOpener;
import io.hamlook.aetheria.utils.compat.*;
import io.hamlook.aetheria.utils.render.RenderUtils;
import io.hamlook.aetheria.utils.render.TextRenderUtils;
import lombok.Getter;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

import java.awt.*;
import java.util.*;
import java.util.List;

import static io.hamlook.aetheria.Resources.*;

public class ConfigEditor extends GuiElement {
    private static final int MAX_WIDTH = 620;
    private static final int SIDEBAR_WIDTH = 170;
    private static final int RIGHT_PANEL_OFFSET = SIDEBAR_WIDTH + 9;
    private static final int RIGHT_PANEL_GAP = 5;
    private static final ResourceLocation[] socialsIco = new ResourceLocation[]{DISCORD, GITHUB, MODRINTH, SKYATLAS};

    private static String socialUrl(int index) {
        switch (index) {
            case 0: return RepoLinks.discord();
            case 1: return RepoLinks.github();
            case 2: return RepoLinks.modrinth();
            default: return RepoLinks.skyatlas();
        }
    }
    private static final long SEARCH_REPEAT_DELAY_MS = 500;
    private static final long SEARCH_REPEAT_RATE_MS = 50;
    private static final int TREE_INDENT = 14;
    private static final int BASE_INDENT = 6;
    private long openedMillis;
    private final LerpingInteger optionsScroll = new LerpingInteger(0, 150);
    private final LerpingInteger categoryScroll = new LerpingInteger(0, 150);
    private final LinkedHashMap<String, ConfigProcessor.ProcessedCategory> processedConfig;
    private final TreeMap<String, Set<ConfigProcessor.ProcessedOption>> searchOptionMap = new TreeMap<>();
    private final HashMap<ConfigProcessor.ProcessedOption, ConfigProcessor.ProcessedCategory> categoryForOption = new HashMap<>();
    private final LerpingInteger minimumSearchSize = new LerpingInteger(0, 150);
    private final GuiElementTextField searchField = new GuiElementTextField("", 0, 20, 0);
    private final List<String> selectedSubcategoryPath = new ArrayList<>();
    private final List<String> anchorSubcategoryPath = new ArrayList<>();
    private final Map<String, Set<List<String>>> expandedSubcategoryPaths = new HashMap<>();
    private final Set<String> categoriesWithTreeOpen = new HashSet<>();
    private static final int TREE_ROW_HEIGHT = 13;
    private static final int REVEAL_STAGGER_MS = 35;
    private final Map<String, Reveal> reveals = new HashMap<>();
    private long frameNow;
    private int lastLayoutW = -1, lastLayoutH = -1, lastLayoutScale = -1;
    private final HashMap<ConfigProcessor.ProcessedOption, List<String>> optionSubcategoryPath = new HashMap<>();
    @Getter
    private String selectedCategory = null;
    private Set<ConfigProcessor.ProcessedCategory> searchedCategories = null;
    private Map<ConfigProcessor.ProcessedCategory, Set<String>> searchedSubcategories = null;
    private Map<ConfigProcessor.ProcessedSubcategory, Set<String>> searchedSubSubcategories = null;
    private Map<ConfigProcessor.ProcessedCategory, Set<Integer>> searchedAccordions = null;
    private Set<ConfigProcessor.ProcessedOption> searchedOptions = null;
    private float optionsBarStart;
    private float optionsBarend;
    private int lastMouseX = 0;
    private int keyboardScrollXCutoff = 0;
    private float categoryBarSize;
    private boolean isDraggingOptionsScroll = false;
    private boolean isDraggingCategoryScroll = false;
    private int dragScrollStartValue = 0;
    private int dragMouseStartY = 0;
    private int searchRepeatKey = 0;
    private long searchRepeatStart = 0;
    private long searchRepeatLast = 0;

    public ConfigEditor(Object config) {
        openedMillis = System.currentTimeMillis();
        processedConfig = ConfigProcessor.create(config);

        for (ConfigProcessor.ProcessedCategory category : processedConfig.values()) {
            for (ConfigProcessor.ProcessedOption option : category.options.values()) {
                categoryForOption.put(option, category);
                optionSubcategoryPath.put(option, Collections.emptyList());
                String combined = category.name + " " + category.desc + " " + option.name + " " + option.desc;
                combined = combined.replaceAll("[^a-zA-Z_ ]", "").toLowerCase();
                for (String word : combined.split("[ _]")) {
                    searchOptionMap.computeIfAbsent(word, k -> new HashSet<>()).add(option);
                }
            }
            indexSubcategoryOptions(category, category.subcategories, new ArrayList<>());
        }
    }

    private String resolveCategoryKey(String categoryOpen) {
        for (Map.Entry<String, ConfigProcessor.ProcessedCategory> category : processedConfig.entrySet()) {
            if (category.getValue().name.equalsIgnoreCase(categoryOpen)) return category.getKey();
        }
        for (Map.Entry<String, ConfigProcessor.ProcessedCategory> category : processedConfig.entrySet()) {
            if (category.getValue().name.toLowerCase().startsWith(categoryOpen.toLowerCase())) return category.getKey();
        }
        for (Map.Entry<String, ConfigProcessor.ProcessedCategory> category : processedConfig.entrySet()) {
            if (category.getValue().name.toLowerCase().contains(categoryOpen.toLowerCase())) return category.getKey();
        }
        return null;
    }

    private void clearSearch() {
        searchField.setFocus(false);
        searchField.setText("");
        search();
    }

    public void resetForOpen() {
        openedMillis = System.currentTimeMillis();
        snapReveals();
        clearSearch();
        resetTransientState();
    }

    @Override
    public void onGuiClosed() {
        snapReveals();
    }

    public void focusSearch(String query) {
        searchField.setText(query);
        search();
        searchField.setFocus(true);
    }

    public void focusCategory(String categoryOpen) {
        String key = resolveCategoryKey(categoryOpen);
        if (key == null) return;
        snapReveals();
        selectedCategory = key;
        anchorSubcategoryPath.clear();
        selectedSubcategoryPath.clear();
        optionsScroll.setValue(0);
    }

    private void resetTransientState() {
        isDraggingOptionsScroll = false;
        isDraggingCategoryScroll = false;
        dragScrollStartValue = 0;
        dragMouseStartY = 0;
        lastMouseButton = -1;
        lastMousePressed = false;
        lastMouseX = 0;
        lastKeyChar = 0;
        lastKeyCode = 0;
        lastKeyPressed = false;
        searchRepeatKey = 0;
        resetOptionTransientState(processedConfig);
    }

    private void resetOptionTransientState(Map<String, ConfigProcessor.ProcessedCategory> categories) {
        for (ConfigProcessor.ProcessedCategory category : categories.values()) {
            resetOptionsTransientState(category.options);
            resetSubcategoriesTransientState(category.subcategories);
        }
    }

    private void resetSubcategoriesTransientState(Map<String, ConfigProcessor.ProcessedSubcategory> subcategories) {
        for (ConfigProcessor.ProcessedSubcategory sub : subcategories.values()) {
            resetOptionsTransientState(sub.options);
            resetSubcategoriesTransientState(sub.subcategories);
        }
    }

    private void resetOptionsTransientState(Map<String, ConfigProcessor.ProcessedOption> options) {
        for (ConfigProcessor.ProcessedOption option : options.values()) {
            if (option.editor != null) option.editor.resetTransientState();
        }
    }

    /**
     * Selects a specific nested {@code @Category} (identified by its field
     * name, e.g. "playerButtons") within a top-level category (identified by
     * its display name, e.g. "Chat Utils"), expanding the tree to reveal it.
     */
    public void openSubcategory(String categoryName, String... subcategoryFieldPath) {
        for (Map.Entry<String, ConfigProcessor.ProcessedCategory> entry : processedConfig.entrySet()) {
            if (entry.getValue().name.equalsIgnoreCase(categoryName)) {
                selectSubcategory(entry.getKey(), Arrays.asList(subcategoryFieldPath));
                return;
            }
        }
    }

    private void indexSubcategoryOptions(ConfigProcessor.ProcessedCategory category, LinkedHashMap<String, ConfigProcessor.ProcessedSubcategory> subcategories, List<String> parentPath) {
        for (Map.Entry<String, ConfigProcessor.ProcessedSubcategory> subEntry : subcategories.entrySet()) {
            ConfigProcessor.ProcessedSubcategory sub = subEntry.getValue();
            List<String> fullPath = new ArrayList<>(parentPath);
            fullPath.add(subEntry.getKey());

            for (ConfigProcessor.ProcessedOption option : sub.options.values()) {
                categoryForOption.put(option, category);
                optionSubcategoryPath.put(option, fullPath);

                String combined = category.name + " " + sub.name + " " + option.name + " " + option.desc + " " + String.join(" ", fullPath);
                String sc = combined.replaceAll("[^a-zA-Z_ ]", "").toLowerCase();
                for (String sw : sc.split("[ _]")) {
                    searchOptionMap.computeIfAbsent(sw, k -> new HashSet<>()).add(option);
                }
            }

            if (!sub.subcategories.isEmpty()) {
                indexSubcategoryOptions(category, sub.subcategories, fullPath);
            }
        }
    }

    private LinkedHashMap<String, ConfigProcessor.ProcessedCategory> getCurrentConfigEditing() {
        LinkedHashMap<String, ConfigProcessor.ProcessedCategory> newMap = new LinkedHashMap<>(processedConfig);
        if (searchedCategories != null) newMap.values().retainAll(searchedCategories);
        return newMap;
    }

    private LinkedHashMap<String, ConfigProcessor.ProcessedOption> getOptionsInCategory(ConfigProcessor.ProcessedCategory cat) {
        LinkedHashMap<String, ConfigProcessor.ProcessedOption> newMap;
        if (!selectedSubcategoryPath.isEmpty()) {
            ConfigProcessor.ProcessedSubcategory sub = walkSubPath(cat, selectedSubcategoryPath);
            if (sub != null) {
                newMap = new LinkedHashMap<>(sub.options);
            } else {
                newMap = new LinkedHashMap<>(cat.options);
            }
        } else {
            newMap = new LinkedHashMap<>(cat.options);
        }

        if (searchedOptions != null) {
            Set<ConfigProcessor.ProcessedOption> retain = new HashSet<>(searchedOptions);
            if (searchedAccordions != null) {
                Set<Integer> visibleAccordions = searchedAccordions.get(cat);
                if (visibleAccordions != null && !visibleAccordions.isEmpty()) {
                    for (ConfigProcessor.ProcessedOption option : newMap.values()) {
                        if (option.editor instanceof GuiOptionEditorAccordion) {
                            int accordionId = ((GuiOptionEditorAccordion) option.editor).getAccordionId();
                            if (visibleAccordions.contains(accordionId)) {
                                retain.add(option);
                            }
                        }
                    }
                }
            }
            newMap.values().retainAll(retain);
        }
        return newMap;
    }

    private static final class VisibleOption {
        private final ConfigProcessor.ProcessedOption option;
        private final int accordionDepth;

        private VisibleOption(ConfigProcessor.ProcessedOption option, int accordionDepth) {
            this.option = option;
            this.accordionDepth = accordionDepth;
        }
    }

    private List<VisibleOption> visibleOptions(ConfigProcessor.ProcessedCategory cat) {
        List<VisibleOption> visible = new ArrayList<>();
        HashMap<Integer, Integer> activeAccordions = new HashMap<>();
        for (ConfigProcessor.ProcessedOption option : getOptionsInCategory(cat).values()) {
            if (option.accordionId >= 0 && !activeAccordions.containsKey(option.accordionId)) continue;

            int accordionDepth = option.accordionId >= 0 ? activeAccordions.get(option.accordionId) + 1 : 0;
            visible.add(new VisibleOption(option, accordionDepth));

            if (option.editor instanceof GuiOptionEditorAccordion) {
                GuiOptionEditorAccordion accordion = (GuiOptionEditorAccordion) option.editor;
                if (accordion.getToggled() || searchedOptions != null) {
                    activeAccordions.put(accordion.getAccordionId(), accordionDepth);
                }
            }
        }
        return visible;
    }

    private void forEachOption(ConfigProcessor.ProcessedCategory cat, int startY, int innerLeft, int innerRight, int innerTop, int innerBottom, int innerPadding, int optionWidthDefault, OptionCallback callback) {
        int y = startY;
        for (VisibleOption visible : visibleOptions(cat)) {
            ConfigProcessor.ProcessedOption option = visible.option;
            int optionWidth = option.accordionId >= 0
                    ? optionWidthDefault - (2 * innerPadding) * visible.accordionDepth
                    : optionWidthDefault;
            GuiOptionEditor editor = option.editor;
            if (editor == null) continue;
            editor.setHovered(false);

            int optionHeight = editor.getHeight();
            if (innerTop + 5 + y + optionHeight > innerTop + 1 && innerTop + 5 + y < innerBottom - 1) {
                int x = (innerLeft + innerRight - optionWidth) / 2 - 5;
                if (callback.apply(editor, x, innerTop + 5 + y, optionWidth)) return;
            }
            y += optionHeight + 5;
        }
    }

    private ConfigProcessor.ProcessedSubcategory walkSubPath(ConfigProcessor.ProcessedCategory cat, List<String> path) {
        ConfigProcessor.ProcessedSubcategory current = null;
        LinkedHashMap<String, ConfigProcessor.ProcessedSubcategory> subs = cat.subcategories;
        for (String key : path) {
            if (!subs.containsKey(key)) return null;
            current = subs.get(key);
            subs = current.subcategories;
        }
        return current;
    }

    private String breadcrumb(ConfigProcessor.ProcessedCategory cat) {
        StringBuilder crumb = new StringBuilder(EnumChatFormatting.WHITE + cat.name);
        LinkedHashMap<String, ConfigProcessor.ProcessedSubcategory> subs = cat.subcategories;
        ConfigProcessor.ProcessedSubcategory current;
        for (String key : selectedSubcategoryPath) {
            current = subs.get(key);
            if (current == null) break;
            crumb.append(EnumChatFormatting.DARK_GRAY).append(" › ").append(EnumChatFormatting.WHITE).append(current.name);
            subs = current.subcategories;
        }
        return crumb.toString();
    }

    private void setSelectedCategory(String category) {
        selectedCategory = category;
        anchorSubcategoryPath.clear();
        selectedSubcategoryPath.clear();
        optionsScroll.setValue(0);
        selectedSubcategoryPath.addAll(resolveVisiblePath(category, anchorSubcategoryPath));
    }

    private static String categoryKey(String catKey) {
        return "c:" + catKey;
    }

    private static String subKey(String catKey, List<String> path) {
        return "s:" + catKey + "/" + String.join("/", path);
    }

    private Reveal reveal(String key, boolean initialOpen) {
        return reveals.computeIfAbsent(key, k -> new Reveal(initialOpen, frameNow));
    }

    private float progress(String key, boolean initialOpen) {
        Reveal reveal = reveals.get(key);
        return reveal == null ? (initialOpen ? 1f : 0f) : reveal.progress(frameNow);
    }

    private boolean isNodeOpen(String key, boolean logicalOpen) {
        if (logicalOpen) return true;
        Reveal reveal = reveals.get(key);
        return reveal != null && reveal.progress(frameNow) > 0f;
    }

    private void startReveal(String key, boolean initialOpen, boolean open, long delayMs) {
        reveals.put(key, reveal(key, initialOpen).start(open, delayMs, frameNow));
    }

    private void mutateTreeState(String catKey, Runnable mutation) {
        boolean wasOpen = categoriesWithTreeOpen.contains(catKey);
        Set<List<String>> before = new HashSet<>();
        for (List<String> path : getExpandedPaths(catKey)) before.add(new ArrayList<>(path));

        mutation.run();

        boolean open = categoriesWithTreeOpen.contains(catKey);
        if (wasOpen != open) startReveal(categoryKey(catKey), wasOpen, open, 0);
        Set<List<String>> after = getExpandedPaths(catKey);
        for (List<String> path : before) {
            if (!after.contains(path)) startReveal(subKey(catKey, path), true, false, (long) path.size() * REVEAL_STAGGER_MS);
        }
        for (List<String> path : after) {
            if (!before.contains(path)) startReveal(subKey(catKey, path), false, true, (long) path.size() * REVEAL_STAGGER_MS);
        }
    }

    private void snapReveals() {
        reveals.clear();
    }

    private static int optionsScrollMax(float optionsTotal, float barSize) {
        return (int) Math.ceil(optionsTotal - barSize * optionsTotal);
    }

    private static int draggedScroll(int startValue, int mouseY, int dragStartY, int dist, float visibleHeight, float totalContent) {
        float scrollDelta = (mouseY - dragStartY) * totalContent / dist;
        int maxScroll = Math.max(0, (int) (totalContent - visibleHeight));
        return Math.max(0, Math.min((int) (startValue + scrollDelta), maxScroll));
    }

    private void applyRootExpand(String catKey) {
        selectedCategory = catKey;
        anchorSubcategoryPath.clear();
        categoriesWithTreeOpen.add(catKey);
        selectedSubcategoryPath.clear();
        selectedSubcategoryPath.addAll(resolveVisiblePath(catKey, anchorSubcategoryPath));
        optionsScroll.setValue(0);
    }

    private void applySubExpand(String catKey, List<String> path) {
        selectedCategory = catKey;
        anchorSubcategoryPath.clear();
        anchorSubcategoryPath.addAll(path);
        expandPath(catKey, path);
        selectedSubcategoryPath.clear();
        selectedSubcategoryPath.addAll(resolveVisiblePath(catKey, path));
        optionsScroll.setValue(0);
    }

    private void clickRootCategory(String catKey) {
        if (catKey.equals(selectedCategory) && categoriesWithTreeOpen.contains(catKey)) {
            mutateTreeState(catKey, () -> {
                categoriesWithTreeOpen.remove(catKey);
                getExpandedPaths(catKey).clear();
                anchorSubcategoryPath.clear();
                selectedSubcategoryPath.clear();
                optionsScroll.setValue(0);
            });
        } else {
            mutateTreeState(catKey, () -> applyRootExpand(catKey));
        }
    }

    private void clickSubcategory(String catKey, List<String> path) {
        selectedCategory = catKey;
        if (path.equals(anchorSubcategoryPath)) {
            if (isPathExpanded(getExpandedPaths(catKey), parentPathOf(path), lastOf(path))) {
                mutateTreeState(catKey, () -> {
                    collapsePath(catKey, path);
                    selectedSubcategoryPath.clear();
                    selectedSubcategoryPath.addAll(path);
                    optionsScroll.setValue(0);
                });
            } else {
                mutateTreeState(catKey, () -> applySubExpand(catKey, path));
            }
        } else if (isAncestorOf(path, anchorSubcategoryPath)) {
            mutateTreeState(catKey, () -> {
                anchorSubcategoryPath.clear();
                anchorSubcategoryPath.addAll(path);
                collapsePath(catKey, path);
                selectedSubcategoryPath.clear();
                selectedSubcategoryPath.addAll(path);
                optionsScroll.setValue(0);
            });
        } else {
            mutateTreeState(catKey, () -> applySubExpand(catKey, path));
        }
    }

    private void selectSubcategory(String catKey, List<String> path) {
        mutateTreeState(catKey, () -> {
            selectedCategory = catKey;
            categoriesWithTreeOpen.add(catKey);
            anchorSubcategoryPath.clear();
            anchorSubcategoryPath.addAll(path);
            expandPath(catKey, path);
            selectedSubcategoryPath.clear();
            selectedSubcategoryPath.addAll(resolveVisiblePath(catKey, path));
            optionsScroll.setValue(0);
        });
    }

    private List<String> resolveVisiblePath(String catKey, List<String> path) {
        ConfigProcessor.ProcessedCategory cat = processedConfig.get(catKey);
        if (cat == null) return new ArrayList<>(path);
        if (path.isEmpty()) {
            if (isRelevant(cat.options)) return new ArrayList<>();
            return descendInto(catKey, cat.subcategories, new ArrayList<>());
        }
        ConfigProcessor.ProcessedSubcategory node = walkSubPath(cat, path);
        if (node == null) return new ArrayList<>(path);
        if (isRelevant(node.options)) return new ArrayList<>(path);
        return descendInto(catKey, node.subcategories, new ArrayList<>(path));
    }

    private List<String> descendInto(String catKey, LinkedHashMap<String, ConfigProcessor.ProcessedSubcategory> subs, List<String> basePath) {
        for (Map.Entry<String, ConfigProcessor.ProcessedSubcategory> entry : subs.entrySet()) {
            List<String> childPath = new ArrayList<>(basePath);
            childPath.add(entry.getKey());
            ConfigProcessor.ProcessedSubcategory child = entry.getValue();
            if (isRelevant(child.options)) {
                expandPath(catKey, childPath);
                return childPath;
            }
            List<String> deeper = descendInto(catKey, child.subcategories, childPath);
            if (!deeper.isEmpty()) {
                expandPath(catKey, deeper);
                return deeper;
            }
        }
        return new ArrayList<>();
    }

    private boolean isRelevant(LinkedHashMap<String, ConfigProcessor.ProcessedOption> options) {
        if (searchedOptions == null) return !options.isEmpty();
        for (ConfigProcessor.ProcessedOption option : options.values()) {
            if (searchedOptions.contains(option)) return true;
        }
        return false;
    }

    private static List<String> parentPathOf(List<String> path) {
        return path.subList(0, Math.max(0, path.size() - 1));
    }

    private static String lastOf(List<String> path) {
        return path.isEmpty() ? null : path.get(path.size() - 1);
    }

    private static boolean isAncestorOf(List<String> candidate, List<String> path) {
        return candidate.size() < path.size() && path.subList(0, candidate.size()).equals(candidate);
    }

    public void search() {
        snapReveals();
        String search = searchField.getText().trim().replaceAll("[^a-zA-Z_ ]", "").toLowerCase();
        searchedCategories = null;
        searchedOptions = null;
        searchedAccordions = null;
        searchedSubcategories = null;
        searchedSubSubcategories = null;

        if (!search.isEmpty()) {
            searchedCategories = new HashSet<>();
            searchedAccordions = new HashMap<>();
            searchedOptions = matchOptions(search);

            searchedSubcategories = new HashMap<>();
            searchedSubSubcategories = new HashMap<>();
            for (ConfigProcessor.ProcessedOption option : searchedOptions) {
                ConfigProcessor.ProcessedCategory cat = categoryForOption.get(option);
                if (cat == null) continue;

                searchedCategories.add(cat);
                searchedAccordions.computeIfAbsent(cat, k -> new HashSet<>()).add(option.accordionId);

                List<String> path = optionSubcategoryPath.get(option);
                if (path != null && !path.isEmpty()) {
                    searchedSubcategories.computeIfAbsent(cat, k -> new HashSet<>()).add(path.get(0));

                    ConfigProcessor.ProcessedSubcategory sub = walkSubPath(cat, path.subList(0, 1));
                    if (sub != null && path.size() >= 2) {
                        searchedSubSubcategories.computeIfAbsent(sub, k -> new HashSet<>()).add(path.get(1));
                    }
                }
            }
        }

        if (selectedCategory != null) {
            selectedSubcategoryPath.clear();
            selectedSubcategoryPath.addAll(resolveVisiblePath(selectedCategory, anchorSubcategoryPath));
        }
    }

    private Set<ConfigProcessor.ProcessedOption> matchOptions(String search) {
        Set<ConfigProcessor.ProcessedOption> matches = null;
        for (String word : search.split(" ")) {
            if (word.trim().isEmpty()) continue;

            Set<ConfigProcessor.ProcessedOption> wordMatches = new HashSet<>();
            StringUtils.subMapWithKeysThatAreSuffixes(word, searchOptionMap).values().forEach(wordMatches::addAll);
            if (wordMatches.isEmpty()) return new HashSet<>();

            if (matches == null) {
                matches = wordMatches;
            } else {
                matches.retainAll(wordMatches);
            }
        }
        return matches == null ? new HashSet<>() : matches;
    }

    public void render() {
        optionsScroll.tick();
        categoryScroll.tick();
        frameNow = System.currentTimeMillis();
        handleKeyboardPresses();

        int nowW = GuiScreenUtils.getScaledWindowWidth();
        int nowH = GuiScreenUtils.getScaledWindowHeight();
        int nowScale = GuiScreenUtils.getScaleFactor();
        if (nowW != lastLayoutW || nowH != lastLayoutH || nowScale != lastLayoutScale) {
            lastLayoutW = nowW;
            lastLayoutH = nowH;
            lastLayoutScale = nowScale;
            snapReveals();
        }

        List<String> tooltipToDisplay = null;

        long currentTime = System.currentTimeMillis();
        long delta = currentTime - openedMillis;

        int screenW = GuiScreenUtils.getScaledWindowWidth();
        int screenH = GuiScreenUtils.getScaledWindowHeight();
        int scaleFactor = GuiScreenUtils.getScaleFactor();
        int[] mouse = KeybindHelper.getMouseCoords(screenW, screenH);
        int mouseX = mouse[0], mouseY = mouse[1];

        handleDragScroll(mouseX, mouseY);

        float opacityFactor = LerpUtils.sigmoidZeroOne(delta / 500f);
        RenderUtils.drawGradientRect(0, 0, 0, screenW, screenH, ThemeContext.withAlpha(ThemeContext.DIM, opacityFactor), ThemeContext.withAlpha(ThemeContext.DIM, opacityFactor));

        int xSize = Math.min(screenW - 100 / scaleFactor, MAX_WIDTH);
        int ySize = Math.min(screenH - 100 / scaleFactor, 400);

        int x = (screenW - xSize) / 2;
        int y = (screenH - ySize) / 2;

        int adjScaleFactor = Math.max(2, scaleFactor);

        int openingXSize = xSize;
        int openingYSize = ySize;
        if (delta < 150) {
            openingXSize = (int) (delta * xSize / 150);
            openingYSize = 5;
        } else if (delta < 300) {
            openingYSize = 5 + (int) (delta - 150) * (ySize - 5) / 150;
        }
        ThemeContext.panel((screenW - openingXSize) / 2, (screenH - openingYSize) / 2, openingXSize, openingYSize, ThemeContext.SURFACE_WINDOW, opacityFactor);
        GlScissorStack.clear();
        GlScissorStack.push((screenW - openingXSize) / 2, (screenH - openingYSize) / 2, (screenW + openingXSize) / 2, (screenH + openingYSize) / 2, scaleFactor);

        ThemeContext.rect(x + 1, y + 1, xSize - 2, 2, ThemeContext.ACCENT);
        ThemeContext.gradientRounded(x + 5, y + 5, xSize - 10, 20, ThemeContext.CORNER_RADIUS,
                ThemeContext.mixArgb(ThemeContext.PANEL, ThemeContext.TEXT, 0.03f), ThemeContext.PANEL, 3);
        ThemeContext.bevel(x + 5, y + 5, xSize - 10, 20, ThemeContext.CORNER_RADIUS,
                ThemeContext.mixArgb(ThemeContext.PANEL, ThemeContext.TEXT, 0.10f),
                ThemeContext.mixArgb(ThemeContext.PANEL, ThemeContext.EDGE, 0.35f));

        FontRenderer fr = MinecraftCompat.getFontRenderer();
        TextRenderUtils.drawStringCenteredScaledMaxWidth("Aetheria" + " " + Aetheria.VERSION + " by " + EnumChatFormatting.RED + "h4mlock", fr, x + xSize / 2f, y + 15, false, 380, ThemeContext.MUTED);
        ThemeContext.panel(x + 4, y + 29, SIDEBAR_WIDTH, ySize - 34, ThemeContext.SURFACE_PANEL);

        int innerPadding = 20 / adjScaleFactor;
        int innerLeft = x + 4 + innerPadding;
        int innerRight = x + 4 + SIDEBAR_WIDTH - innerPadding;
        int innerTop = y + 49 + innerPadding;
        int innerBottom = y + ySize - 5 - innerPadding;
        ThemeContext.inset(innerLeft, innerTop, innerRight - innerLeft, innerBottom - innerTop);

        GlScissorStack.push(innerLeft + 1, innerTop + 1, innerRight - 1, innerBottom - 1, scaleFactor);

        int catY = -categoryScroll.getValue();

        LinkedHashMap<String, ConfigProcessor.ProcessedCategory> currentConfigEditing = getCurrentConfigEditing();
        for (Map.Entry<String, ConfigProcessor.ProcessedCategory> entry : currentConfigEditing.entrySet()) {
            if (selectedCategory == null || !currentConfigEditing.containsKey(selectedCategory)) {
                setSelectedCategory(entry.getKey());
            }
            String catKey = entry.getKey();
            ConfigProcessor.ProcessedCategory cat = entry.getValue();
            boolean isSelectedRoot = catKey.equals(selectedCategory);

            int categoryColor = isSelectedRoot ? ThemeContext.ACCENT : ThemeContext.TEXT;
            boolean hasChildren = !cat.subcategories.isEmpty();
            boolean catOpen = isNodeOpen(categoryKey(catKey), categoriesWithTreeOpen.contains(catKey));
            String indicator = hasChildren ? (catOpen ? "▼ " : "▶ ") : "  ";
            int rowY = y + 70 + catY;
            ThemeContext.text(fr, indicator + cat.name, innerLeft + 9 + BASE_INDENT, rowY, categoryColor);
            catY += 15;

            Set<List<String>> paths = getExpandedPaths(catKey);
            if (catOpen) {
                boolean categoryHasSelection = !selectedSubcategoryPath.isEmpty() && isSelectedRoot;
                int rootStartCatY = catY;
                int rootFull = fullGroupHeight(catKey, cat.subcategories, cat, paths, new ArrayList<>(), 1);
                float rootReveal = progress(categoryKey(catKey), true);
                int rootClip = (int) (rootFull * rootReveal);
                boolean clipped = rootClip > 0;
                if (clipped) GlScissorStack.push(innerLeft, y + 70 + rootStartCatY, innerRight, y + 70 + rootStartCatY + rootClip, scaleFactor);
                try {
                    if (rootClip > 0) {
                        catY = renderSubTree(catKey, cat.subcategories, cat, paths, 1, catY, y, innerLeft, innerRight, fr,
                                new ArrayList<>(), categoryHasSelection, rootReveal, scaleFactor);
                    }
                } finally {
                    if (clipped) GlScissorStack.pop(scaleFactor);
                }
                if (rootClip < rootFull) catY = rootStartCatY + rootClip;
            }
        }
        catY += SIDEBAR_CONTENT_PADDING;

        float categoryTotal = catY + categoryScroll.getValue();
        float catBarSize = categoryTotal > 0
                ? LerpUtils.clampZeroOne((float) (innerBottom - innerTop - 2) / categoryTotal)
                : 1;
        float catBarStart = categoryTotal > 0 ? categoryScroll.getValue() / categoryTotal : 0f;
        float catBarEnd = catBarStart + catBarSize;
        if (catBarEnd > 1) {
            categoryScroll.setValue((int) Math.ceil(categoryTotal - catBarSize * categoryTotal));
        }
        int catDist = innerBottom - innerTop - 12;
        if (categoryTotal > innerBottom - innerTop - 2) {
            DrawContextUtils.fill(innerLeft + 2, innerTop + 5, innerLeft + 7, innerBottom - 5, ThemeContext.INSET);
            DrawContextUtils.fill(innerLeft + 3, innerTop + 6 + (int) (catDist * catBarStart), innerLeft + 6, innerTop + 6 + (int) (catDist * catBarEnd), ThemeContext.ACCENT);
        }

        if (categoryTotal > innerBottom - innerTop - 2) {
            ThemeContext.scrollFade(innerLeft, innerTop, innerRight - innerLeft, 12, true);
            ThemeContext.scrollFade(innerLeft, innerBottom - 12, innerRight - innerLeft, 12, false);
        }

        GlScissorStack.pop(scaleFactor);

        TextRenderUtils.drawStringCenteredScaledMaxWidth("Categories", fr, x + 4 + SIDEBAR_WIDTH / 2f, y + 44, false, 120, ThemeContext.ACCENT);

        ThemeContext.panel(x + RIGHT_PANEL_OFFSET, y + 29, xSize - RIGHT_PANEL_OFFSET - RIGHT_PANEL_GAP, ySize - 34, ThemeContext.SURFACE_PANEL);

        innerLeft = x + RIGHT_PANEL_OFFSET + innerPadding;
        innerRight = x + xSize - 5 - innerPadding;
        innerBottom = y + ySize - 5 - innerPadding;

        float searchFieldCenterY = innerTop - (20 + innerPadding) / 2f;

        GlStateManagerCompat.color(1, 1, 1, 1);
        TextureCompat.drawBoundTextured(SEARCH_ICON, innerRight - 20, searchFieldCenterY - 9, 18, 18, 0, 0, 1, 1);

        minimumSearchSize.tick();
        boolean shouldShow = !searchField.getText().trim().isEmpty() || searchField.getFocus();
        if (shouldShow && minimumSearchSize.getTarget() < 30) {
            minimumSearchSize.setTarget(30);
            minimumSearchSize.resetTimer();
        } else if (!shouldShow && minimumSearchSize.getTarget() > 0) {
            minimumSearchSize.setTarget(0);
            minimumSearchSize.resetTimer();
        }

        int rightStuffLen = 20;
        if (minimumSearchSize.getValue() > 1) {
            int strLen = MinecraftCompat.getFontRenderer().getStringWidth(searchField.getText()) + 10;
            if (!shouldShow) strLen = 0;

            int len = Math.max(strLen, minimumSearchSize.getValue());
            searchField.setSize(len, 18);
            searchField.render(innerRight - 25 - len, (int) (searchFieldCenterY - 9));

            rightStuffLen += 5 + len;
        }

        if (getSelectedCategory() != null && currentConfigEditing.containsKey(getSelectedCategory())) {
            ConfigProcessor.ProcessedCategory cat = currentConfigEditing.get(getSelectedCategory());
            TextRenderUtils.drawStringScaledMaxWidth(breadcrumb(cat), fr, innerLeft + 5, y + 32, false, innerRight - innerLeft - 20, ThemeContext.TEXT);
            TextRenderUtils.drawStringScaledMaxWidth(cat.desc, fr, innerLeft + 5, y + 43, true, innerRight - innerLeft - rightStuffLen - 10, ThemeContext.MUTED);
        }

        ThemeContext.inset(innerLeft, innerTop, innerRight - innerLeft, innerBottom - innerTop);

        GlScissorStack.push(innerLeft + 1, innerTop + 1, innerRight - 1, innerBottom - 1, scaleFactor);
        float barSize = 1;
        int optionContent = optionContentHeight();

        if (getSelectedCategory() != null && currentConfigEditing.containsKey(getSelectedCategory())) {
            ConfigProcessor.ProcessedCategory cat = currentConfigEditing.get(getSelectedCategory());
            int optionWidthDefault = innerRight - innerLeft - 20;
            GlStateManagerCompat.enableDepth();
            forEachOption(cat, -optionsScroll.getValue(), innerLeft, innerRight, innerTop, innerBottom, innerPadding, optionWidthDefault, (ed, edX, edY, edW) -> {
                boolean hover = mouseX >= edX && mouseX <= edX + edW && mouseY >= edY && mouseY <= edY + ed.getHeight();
                ed.setHovered(hover);
                ed.render(edX, edY, edW);
                return false;
            });
            GlStateManagerCompat.disableDepth();
            if (optionContent > 0) {
                barSize = LerpUtils.clampZeroOne((float) (innerBottom - innerTop - 2) / (optionContent + 5));
            }
        }

        if (searchedOptions != null && searchedOptions.isEmpty()) {
            TextRenderUtils.drawStringCenteredScaledMaxWidth("No options match \"" + searchField.getText().trim() + "\"",
                    fr, (innerLeft + innerRight) / 2f, innerTop + 20, false, innerRight - innerLeft - 20, ThemeContext.MUTED);
        } else if (searchedOptions == null
                && getSelectedCategory() != null
                && currentConfigEditing.containsKey(getSelectedCategory())) {
            ConfigProcessor.ProcessedCategory cat = currentConfigEditing.get(getSelectedCategory());
            if (visibleOptions(cat).isEmpty()) {
                TextRenderUtils.drawStringCenteredScaledMaxWidth("No options here - open a category on the left",
                        fr, (innerLeft + innerRight) / 2f, innerTop + 20, false, innerRight - innerLeft - 20, ThemeContext.MUTED);
            }
        }

        if (optionContent + 5 > innerBottom - innerTop - 2) {
            ThemeContext.scrollFade(innerLeft, innerTop, innerRight - innerLeft, 12, true);
            ThemeContext.scrollFade(innerLeft, innerBottom - 12, innerRight - innerLeft, 12, false);
        }

        GlScissorStack.pop(scaleFactor);

        optionsBarStart = optionContent > 0 ? optionsScroll.getValue() / (float) optionContent : 0f;
        optionsBarend = optionsBarStart + barSize;
        if (optionsBarend > 1) {
            optionsBarend = 1;
            if (optionsScroll.getTarget() / (float) optionContent + barSize < 1) {
                int target = optionsScroll.getTarget();
                optionsScroll.setValue(optionsScrollMax(optionContent, barSize));
                optionsScroll.setTarget(target);
            } else {
                optionsScroll.setValue(optionsScrollMax(optionContent, barSize));
            }
        }
        int dist = innerBottom - innerTop - 12;
        if (optionContent + 5 > innerBottom - innerTop - 2) {
            DrawContextUtils.fill(innerRight - 10, innerTop + 5, innerRight - 5, innerBottom - 5, ThemeContext.INSET);
            DrawContextUtils.fill(innerRight - 9, innerTop + 6 + (int) (dist * optionsBarStart), innerRight - 6, innerTop + 6 + (int) (dist * optionsBarend), ThemeContext.ACCENT);
        }

        // Draw popovers after scrollbars so color pickers and dropdowns own the top render layer.
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
        if (getSelectedCategory() != null && currentConfigEditing.containsKey(getSelectedCategory())) {
            ConfigProcessor.ProcessedCategory cat = currentConfigEditing.get(getSelectedCategory());
            int optionWidthDefault = innerRight - innerLeft - 20;

            GlStateManagerCompat.translate(0, 0, 10);
            GlStateManagerCompat.enableDepth();
            forEachOption(cat, -optionsScroll.getValue(), innerLeft, innerRight, innerTop, innerBottom, innerPadding, optionWidthDefault, (ed, edX, edY, edW) -> {
                ed.renderOverlay(edX, edY, edW);
                return false;
            });
            GlStateManagerCompat.disableDepth();
            GlStateManagerCompat.translate(0, 0, -10);
        }
        GL11.glEnable(GL11.GL_SCISSOR_TEST);

        for (int socialIndex = 0; socialIndex < socialsIco.length; socialIndex++) {
            GlStateManagerCompat.color(1, 1, 1, 1);
            int socialLeft = x + xSize - 23 - 18 * socialIndex;
            TextureCompat.drawBoundTextured(socialsIco[socialIndex], socialLeft, y + 7, 16, 16, 0, 0, 1, 1);

            if (mouseX >= socialLeft && mouseX <= socialLeft + 16 && mouseY >= y + 6 && mouseY <= y + 23) {
                tooltipToDisplay = Lists.newArrayList(EnumChatFormatting.YELLOW + "Go to: " + EnumChatFormatting.RESET + socialUrl(socialIndex));
            }
        }

        GlScissorStack.clear();

        if (tooltipToDisplay != null) {
            TextRenderUtils.drawHoveringText(tooltipToDisplay, mouseX, mouseY, screenW, screenH, -1, fr);
        }

        GlStateManagerCompat.translate(0, 0, -2);
    }

    private int fullGroupHeight(String catKey, LinkedHashMap<String, ConfigProcessor.ProcessedSubcategory> subs,
                                Object parent, Set<List<String>> paths, List<String> parentPath, int depth) {
        int height = 0;
        for (Map.Entry<String, ConfigProcessor.ProcessedSubcategory> entry : getVisibleSubcategories(subs, parent, depth)) {
            height += TREE_ROW_HEIGHT;
            List<String> childPath = new ArrayList<>(parentPath);
            childPath.add(entry.getKey());
            if (isNodeOpen(subKey(catKey, childPath), isPathExpanded(paths, parentPath, entry.getKey()))
                    && !entry.getValue().subcategories.isEmpty()) {
                height += fullGroupHeight(catKey, entry.getValue().subcategories, entry.getValue(), paths, childPath, depth + 1);
            }
        }
        return height;
    }

    private int visibleGroupHeight(String catKey, LinkedHashMap<String, ConfigProcessor.ProcessedSubcategory> subs,
                                   Object parent, Set<List<String>> paths, List<String> parentPath) {
        int height = 0;
        for (Map.Entry<String, ConfigProcessor.ProcessedSubcategory> entry : getVisibleSubcategories(subs, parent, 1)) {
            height += TREE_ROW_HEIGHT;
            List<String> childPath = new ArrayList<>(parentPath);
            childPath.add(entry.getKey());
            String nodeKey = subKey(catKey, childPath);
            boolean logical = isPathExpanded(paths, parentPath, entry.getKey());
            if (isNodeOpen(nodeKey, logical) && !entry.getValue().subcategories.isEmpty()) {
                height += (int) (fullGroupHeight(catKey, entry.getValue().subcategories, entry.getValue(), paths, childPath, 2)
                        * progress(nodeKey, logical));
            }
        }
        return height;
    }

    private int groupClipHeight(String catKey, LinkedHashMap<String, ConfigProcessor.ProcessedSubcategory> subs,
                                Object parent, Set<List<String>> paths, List<String> parentPath, int depth,
                                String nodeKey, boolean logical) {
        return (int) (fullGroupHeight(catKey, subs, parent, paths, parentPath, depth) * progress(nodeKey, logical));
    }

    private int renderSubTree(String catKey, LinkedHashMap<String, ConfigProcessor.ProcessedSubcategory> subs, Object parent, Set<List<String>> expandedPaths, int depth, int catY, int y, int innerLeft, int innerRight, FontRenderer fr, List<String> parentPath, boolean parentInSelection, float reveal, int scaleFactor) {
        if (reveal <= 0f) return catY;
        List<Map.Entry<String, ConfigProcessor.ProcessedSubcategory>> visible = getVisibleSubcategories(subs, parent, depth);
        int lineX = innerLeft + 9 + BASE_INDENT + TREE_INDENT * (depth - 1);
        int textBaseX = innerLeft + 9 + BASE_INDENT + TREE_INDENT * depth;
        int parentHeight = depth == 1 ? 15 : TREE_ROW_HEIGHT;
        int parentCenterY = y + 70 + catY - parentHeight;
        int currentCatY = catY;
        int lastItemY = currentCatY;

        boolean subtreeContainsSelection = parentInSelection;
        int firstAncestorY = -1;
        int lastAncestorY = -1;

        for (Map.Entry<String, ConfigProcessor.ProcessedSubcategory> subEntry : visible) {
            lastItemY = currentCatY;
            List<String> childPath = new ArrayList<>(parentPath);
            childPath.add(subEntry.getKey());
            String nodeKey = subKey(catKey, childPath);
            boolean logical = isPathExpanded(expandedPaths, parentPath, subEntry.getKey());
            boolean inPath = isNodeOpen(nodeKey, logical);
            float childReveal = inPath ? progress(nodeKey, logical) : 0f;
            int itemCenterY = y + 70 + currentCatY;

            boolean isDeepest = selectedSubcategoryPath.equals(childPath);
            boolean isAncestor = !selectedSubcategoryPath.isEmpty() &&
                    selectedSubcategoryPath.size() >= childPath.size() &&
                    selectedSubcategoryPath.subList(0, childPath.size()).equals(childPath);
            boolean thisInSelection = isDeepest || isAncestor;
            if (thisInSelection) {
                subtreeContainsSelection = true;
                if (firstAncestorY == -1) firstAncestorY = currentCatY;
                lastAncestorY = currentCatY;
            }

            int hColor = thisInSelection ? ThemeContext.ACCENT : ThemeContext.LINE;
            DrawContextUtils.fill(lineX, itemCenterY + 4, textBaseX - 2, itemCenterY + 5, hColor);
            boolean hasChildren = !subEntry.getValue().subcategories.isEmpty();
            String indicator = hasChildren ? (inPath ? "▼ " : "▶ ") : "  ";
            if (isDeepest) ThemeContext.rect(textBaseX - 3, itemCenterY - 2, 2, 12, ThemeContext.ACCENT);
            int textColor = isDeepest ? ThemeContext.TEXT : hasChildren && inPath ? ThemeContext.TEXT : ThemeContext.MUTED;
            ThemeContext.text(fr, indicator + subEntry.getValue().name, textBaseX, itemCenterY, textColor);
            currentCatY += TREE_ROW_HEIGHT;

            if (inPath && hasChildren) {
                int groupStartCatY = currentCatY;
                int full = fullGroupHeight(catKey, subEntry.getValue().subcategories, subEntry.getValue(), expandedPaths, childPath, depth + 1);
                int clip = groupClipHeight(catKey, subEntry.getValue().subcategories, subEntry.getValue(), expandedPaths, childPath, depth + 1, nodeKey, logical);
                boolean clipped = clip > 0;
                if (clipped) GlScissorStack.push(innerLeft, y + 70 + groupStartCatY, innerRight, y + 70 + groupStartCatY + clip, scaleFactor);
                try {
                    if (clip > 0) {
                        currentCatY = renderSubTree(catKey, subEntry.getValue().subcategories, subEntry.getValue(),
                                expandedPaths, depth + 1, groupStartCatY, y, innerLeft, innerRight, fr, childPath, thisInSelection, childReveal, scaleFactor);
                    }
                } finally {
                    if (clipped) GlScissorStack.pop(scaleFactor);
                }
                if (clip < full) currentCatY = groupStartCatY + clip;
            }
        }

        if (!visible.isEmpty()) {
            int trunkStart = parentCenterY + parentHeight / 2 + 3;
            int trunkEnd = y + 70 + lastItemY + 4;
            if (subtreeContainsSelection && firstAncestorY != -1) {
                int cyanEnd = y + 70 + lastAncestorY + 4;
                DrawContextUtils.fill(lineX, trunkStart, lineX + 1, cyanEnd, ThemeContext.ACCENT);
                if (cyanEnd < trunkEnd) DrawContextUtils.fill(lineX, cyanEnd, lineX + 1, trunkEnd, ThemeContext.LINE);
            } else {
                DrawContextUtils.fill(lineX, trunkStart, lineX + 1, trunkEnd, ThemeContext.LINE);
            }
        }
        return currentCatY;
    }

    private List<Map.Entry<String, ConfigProcessor.ProcessedSubcategory>> getVisibleSubcategories(LinkedHashMap<String, ConfigProcessor.ProcessedSubcategory> subs, Object parent, int depth) {
        List<Map.Entry<String, ConfigProcessor.ProcessedSubcategory>> visible = new ArrayList<>();

        Set<String> matchedSubs = null;
        if (searchedSubcategories != null) {
            if (depth == 1) {
                matchedSubs = searchedSubcategories.get((ConfigProcessor.ProcessedCategory) parent);
            } else if (searchedSubSubcategories != null && parent instanceof ConfigProcessor.ProcessedSubcategory) {
                matchedSubs = searchedSubSubcategories.get((ConfigProcessor.ProcessedSubcategory) parent);
            }
        }

        for (Map.Entry<String, ConfigProcessor.ProcessedSubcategory> subEntry : subs.entrySet()) {
            if (matchedSubs == null || matchedSubs.contains(subEntry.getKey())) {
                visible.add(subEntry);
            }
        }
        return visible;
    }

    public boolean mouseInput(int mouseX, int mouseY) {
        lastMouseButton = MouseCompat.getEventButton();
        lastMousePressed = MouseCompat.getEventButtonState();
        return mouseInput(mouseX, mouseY, lastMouseButton, lastMousePressed);
    }

    private int lastMouseButton = -1;
    private boolean lastMousePressed = false;

    public boolean mouseInput(int mouseX, int mouseY, int button, boolean pressed) {
        frameNow = System.currentTimeMillis();
        lastMouseButton = button;
        lastMousePressed = pressed;
        lastMouseX = mouseX;

        if (!lastMousePressed && lastMouseButton == 0) {
            isDraggingOptionsScroll = false;
            isDraggingCategoryScroll = false;
        }

        int screenW2 = GuiScreenUtils.getScaledWindowWidth();
        int screenH2 = GuiScreenUtils.getScaledWindowHeight();
        int scaleFactor2 = GuiScreenUtils.getScaleFactor();

        int xSize = Math.min(screenW2 - 100 / scaleFactor2, MAX_WIDTH);
        int ySize = Math.min(screenH2 - 100 / scaleFactor2, 400);

        int x = (screenW2 - xSize) / 2;
        int y = (screenH2 - ySize) / 2;

        int adjScaleFactor = Math.max(2, scaleFactor2);

        int innerPadding = 20 / adjScaleFactor;
        int innerTop = y + 49 + innerPadding;
        int innerBottom = y + ySize - 5 - innerPadding;
        int innerLeft = x + RIGHT_PANEL_OFFSET + innerPadding;
        int innerRight = x + xSize - 5 - innerPadding;
        float searchFieldCenterY = innerTop - (20 + innerPadding) / 2f;

        int dist = innerBottom - innerTop - 12;
        int optionsBarStartY = innerTop + 6 + (int) (dist * optionsBarStart);
        int optionsBarEndY = innerTop + 6 + (int) (dist * optionsBarend);
        int optionsBarStartX = innerRight - 12;
        int optionsBarEndX = innerRight - 3;

        int categoryContent = computeCategoryHeight();
        int categoryY = -categoryScroll.getValue() + categoryContent;
        int catDist = innerBottom - innerTop - 12;
        float categoryTotalM = categoryY + categoryScroll.getValue();
        float catBarStart = categoryTotalM > 0 ? categoryScroll.getValue() / categoryTotalM : 0f;
        categoryBarSize = LerpUtils.clampZeroOne((float) (innerBottom - innerTop - 2) / Math.max(1, categoryY + 5 + categoryScroll.getValue()));
        float catBarEnd = catBarStart + categoryBarSize;
        int categoryBarStartY = innerTop + 6 + (int) (catDist * catBarStart);
        int categoryBarEndY = innerTop + 6 + (int) (catDist * catBarEnd);
        int categoryBarStartX = x + innerPadding + 7;
        int categoryBarEndX = x + innerPadding + 12;
        keyboardScrollXCutoff = innerLeft - 10;
        int barViewport = innerBottom - innerTop - 2;
        boolean optionsScrollVisible = optionContentHeight() + 5 > barViewport;
        boolean categoryScrollVisible = categoryContent > barViewport;
        if (lastMousePressed && lastMouseButton == 0) {
            if (optionsScrollVisible && mouseX >= optionsBarStartX && mouseX <= optionsBarEndX && mouseY > innerTop + 6 && mouseY < innerBottom - 6) {
                if (mouseY >= optionsBarStartY && mouseY <= optionsBarEndY) {
                    isDraggingOptionsScroll = true;
                    dragMouseStartY = mouseY;
                    dragScrollStartValue = optionsScroll.getValue();
                } else {
                    int optionY = -optionsScroll.getValue() + computeOptionHeight();
                    int visibleHeight = innerBottom - innerTop - 2;
                    int maxScroll = Math.max(0, optionY + optionsScroll.getValue() - visibleHeight);
                    int newScroll = Math.max(0, Math.min((int) ((mouseY - innerTop - 6) / (float) dist * (optionY + optionsScroll.getValue())), maxScroll));
                    optionsScroll.setValue(newScroll);
                    optionsScroll.setTarget(newScroll);
                }
                return true;
            }
            if (categoryScrollVisible && mouseX >= categoryBarStartX && mouseX <= categoryBarEndX && mouseY > innerTop + 6 && mouseY < innerBottom - 6) {
                if (mouseY >= categoryBarStartY && mouseY <= categoryBarEndY) {
                    isDraggingCategoryScroll = true;
                    dragMouseStartY = mouseY;
                    dragScrollStartValue = categoryScroll.getValue();
                } else {
                    int catY = -categoryScroll.getValue() + categoryContent;
                    int visibleHeight = innerBottom - innerTop - 2;
                    int maxScroll = Math.max(0, catY + categoryScroll.getValue() - visibleHeight);
                    int newScroll = Math.max(0, Math.min((int) ((mouseY - innerTop - 6) / (float) dist * (catY + categoryScroll.getValue())), maxScroll));
                    categoryScroll.setValue(newScroll);
                    categoryScroll.setTarget(newScroll);
                }
                return true;
            }

            boolean inIcon = mouseX >= innerRight - 20 && mouseX <= innerRight - 2
                    && mouseY >= searchFieldCenterY - 9 && mouseY <= searchFieldCenterY + 9;
            int strLen = MinecraftCompat.getFontRenderer().getStringWidth(searchField.getText()) + 10;
            int len = Math.max(strLen, minimumSearchSize.getValue());
            boolean inTextRect = minimumSearchSize.getValue() > 1
                    && mouseX >= innerRight - 25 - len && mouseX <= innerRight - 25
                    && mouseY >= searchFieldCenterY - 9 && mouseY <= searchFieldCenterY + 9;
            searchField.setFocus(inIcon || inTextRect);

            if (inTextRect) {
                String old = searchField.getText();
                searchField.mouseClicked(mouseX, mouseY, lastMouseButton);

                if (!searchField.getText().equals(old)) search();
            }
        }

        int dWheel = MouseCompat.getEventDWheel();
        if (mouseY > innerTop && mouseY < innerBottom && dWheel != 0) {
            if (dWheel < 0) dWheel = -1;
            if (dWheel > 0) dWheel = 1;

            if (mouseX < innerLeft) {
                int newTarget = categoryScroll.getTarget() - dWheel * 30;
                if (newTarget < 0) newTarget = 0;

                int catY = -newTarget + categoryContent;
                float catBarSize = catY > 0 ? LerpUtils.clampZeroOne((float) (innerBottom - innerTop - 2) / (catY + newTarget)) : 1;
                int barMax = (int) Math.floor((catY + newTarget) - catBarSize * (catY + newTarget));
                if (newTarget > barMax) newTarget = barMax;
                categoryScroll.setTarget(newTarget);
                categoryScroll.resetTimer();
            } else {
                int newTarget = optionsScroll.getTarget() - dWheel * 30;
                if (newTarget < 0) newTarget = 0;

                float barSize = 1;
                int optionY = -newTarget;
                if (getSelectedCategory() != null && getCurrentConfigEditing().containsKey(getSelectedCategory())) {
                    ConfigProcessor.ProcessedCategory cat = getCurrentConfigEditing().get(getSelectedCategory());
                    for (VisibleOption visible : visibleOptions(cat)) {
                        GuiOptionEditor editor = visible.option.editor;
                        if (editor == null) continue;
                        optionY += editor.getHeight() + 5;
                        if (optionY > 0) {
                            barSize = LerpUtils.clampZeroOne((float) (innerBottom - innerTop - 2) / (optionY + 5 + newTarget));
                        }
                    }
                }

                int barMax = Math.max(0, (int) Math.floor((optionY + 5 + newTarget) - barSize * (optionY + 5 + newTarget)));
                if (newTarget > barMax) newTarget = barMax;
                optionsScroll.setTarget(newTarget);
                optionsScroll.resetTimer();
            }
        } else if (lastMousePressed && lastMouseButton == 0) {
            int catY = -categoryScroll.getValue();
            int treeClickLeft = x + 4 + innerPadding + 8;
            int treeClickRight = x + 4 + SIDEBAR_WIDTH - innerPadding;
            for (Map.Entry<String, ConfigProcessor.ProcessedCategory> entry : getCurrentConfigEditing().entrySet()) {
                if (getSelectedCategory() == null) setSelectedCategory(entry.getKey());

                String ck = entry.getKey();
                if (mouseY >= y + 70 + catY - 7 && mouseY <= y + 70 + catY + 7 && mouseX >= treeClickLeft && mouseX <= treeClickRight) {
                    clickRootCategory(ck);
                    return true;
                }
                catY += 15;

                boolean catOpen = isNodeOpen(categoryKey(ck), categoriesWithTreeOpen.contains(ck));
                if (catOpen) {
                    Set<List<String>> paths = getExpandedPaths(ck);
                    int rootFull = fullGroupHeight(ck, entry.getValue().subcategories, entry.getValue(), paths, new ArrayList<>(), 1);
                    int rootClip = (int) (rootFull * progress(categoryKey(ck), true));
                    int clipBottom = y + 70 + catY + Math.min(rootClip, rootFull);
                    int result = handleSubTreeClick(entry.getValue().subcategories, entry.getValue(), new ArrayList<>(), 1, catY, mouseX, mouseY, y, ck, treeClickLeft, treeClickRight, clipBottom);
                    if (result == -1) return true;
                    catY = result;
                }
            }

            for (int socialIndex = 0; socialIndex < socialsIco.length; socialIndex++) {
                int socialLeft = x + xSize - 23 - 18 * socialIndex;
                if (mouseX >= socialLeft && mouseX <= socialLeft + 16 && mouseY >= y + 6 && mouseY <= y + 23) {
                    UrlOpener.open(socialUrl(socialIndex));
                    return true;
                }
            }
        }

        if (getSelectedCategory() != null && getCurrentConfigEditing().containsKey(getSelectedCategory())) {
            int optionWidthDefault = innerRight - innerLeft - 20;
            ConfigProcessor.ProcessedCategory cat = getCurrentConfigEditing().get(getSelectedCategory());
            boolean[] consumed = {false};
            forEachOption(cat, -optionsScroll.getValue(), innerLeft, innerRight, innerTop, innerBottom, innerPadding, optionWidthDefault, (ed, edX, edY, edW) -> {
                if (ed.mouseInputOverlay(edX, edY, edW, mouseX, mouseY, lastMouseButton, lastMousePressed)) {
                    consumed[0] = true;
                    return true;
                }
                return false;
            });
            if (consumed[0]) return true;
        }

        if (mouseX > innerLeft && mouseX < innerRight && mouseY > innerTop && mouseY < innerBottom) {
            if (getSelectedCategory() != null && getCurrentConfigEditing().containsKey(getSelectedCategory())) {
                int optionWidthDefault = innerRight - innerLeft - 20;
                ConfigProcessor.ProcessedCategory cat = getCurrentConfigEditing().get(getSelectedCategory());
                boolean[] consumed = {false};
                forEachOption(cat, -optionsScroll.getValue(), innerLeft, innerRight, innerTop, innerBottom, innerPadding, optionWidthDefault, (ed, edX, edY, edW) -> {
                    if (ed.mouseInput(edX, edY, edW, mouseX, mouseY, lastMouseButton, lastMousePressed)) {
                        consumed[0] = true;
                        return true;
                    }
                    return false;
                });
                if (consumed[0]) return true;
            }
        }

        return true;
    }

    private int handleSubTreeClick(LinkedHashMap<String, ConfigProcessor.ProcessedSubcategory> subs, Object parent, List<String> parentPath, int depth, int catY, int mouseX, int mouseY, int y, String catKey, int treeClickLeft, int treeClickRight, int clipBottom) {
        List<Map.Entry<String, ConfigProcessor.ProcessedSubcategory>> visible = getVisibleSubcategories(subs, parent, depth);
        Set<List<String>> expandedPaths = getExpandedPaths(catKey);
        for (Map.Entry<String, ConfigProcessor.ProcessedSubcategory> subEntry : visible) {
            List<String> childPath = new ArrayList<>(parentPath);
            childPath.add(subEntry.getKey());
            int rowTop = y + 70 + catY;
            if (rowTop + 9 <= clipBottom && mouseY >= rowTop - 9 && mouseY <= rowTop + 9
                    && mouseX >= treeClickLeft && mouseX <= treeClickRight) {
                clickSubcategory(catKey, childPath);
                return -1;
            }
            catY += TREE_ROW_HEIGHT;

            String nodeKey = subKey(catKey, childPath);
            boolean logical = isPathExpanded(expandedPaths, parentPath, subEntry.getKey());
            if (isNodeOpen(nodeKey, logical) && !subEntry.getValue().subcategories.isEmpty()) {
                int clip = groupClipHeight(catKey, subEntry.getValue().subcategories, subEntry.getValue(),
                        expandedPaths, childPath, depth + 1, nodeKey, logical);
                int childClipBottom = y + 70 + catY + clip;
                int result = handleSubTreeClick(subEntry.getValue().subcategories, subEntry.getValue(), childPath,
                        depth + 1, catY, mouseX, mouseY, y, catKey, treeClickLeft, treeClickRight, childClipBottom);
                if (result == -1) return -1;
                catY = result;
            }
        }
        return catY;
    }

    private Set<List<String>> getExpandedPaths(String catKey) {
        return expandedSubcategoryPaths.computeIfAbsent(catKey, k -> new HashSet<>());
    }

    private boolean isPathExpanded(Set<List<String>> paths, List<String> parentPath, String key) {
        if (paths == null || paths.isEmpty() || key == null) return false;
        List<String> target = new ArrayList<>(parentPath);
        target.add(key);
        return paths.contains(target);
    }

    private void expandPath(String catKey, List<String> path) {
        Set<List<String>> paths = getExpandedPaths(catKey);
        for (int i = 1; i <= path.size(); i++) {
            paths.add(new ArrayList<>(path.subList(0, i)));
        }
    }

    private void collapsePath(String catKey, List<String> path) {
        Set<List<String>> paths = getExpandedPaths(catKey);
        paths.removeIf(p -> p.size() >= path.size() && p.subList(0, path.size()).equals(path));
    }

    private static final int SIDEBAR_CONTENT_PADDING = 15;

    private int computeCategoryHeight() {
        int h = SIDEBAR_CONTENT_PADDING;
        for (Map.Entry<String, ConfigProcessor.ProcessedCategory> entry : getCurrentConfigEditing().entrySet()) {
            h += 15;
            String catKey = entry.getKey();
            boolean open = isNodeOpen(categoryKey(catKey), categoriesWithTreeOpen.contains(catKey));
            if (open) {
                ConfigProcessor.ProcessedCategory cat = processedConfig.get(catKey);
                if (cat != null) {
                    Set<List<String>> paths = getExpandedPaths(catKey);
                    int rootFull = fullGroupHeight(catKey, cat.subcategories, cat, paths, new ArrayList<>(), 1);
                    int rootClip = (int) (rootFull * progress(categoryKey(catKey), true));
                    h += Math.min(rootClip, visibleGroupHeight(catKey, cat.subcategories, cat, paths, new ArrayList<>()));
                }
            }
        }
        return h;
    }

    private int computeOptionHeight() {
        int h = 5;
        if (getSelectedCategory() != null && getCurrentConfigEditing().containsKey(getSelectedCategory())) {
            ConfigProcessor.ProcessedCategory cat = getCurrentConfigEditing().get(getSelectedCategory());
            for (VisibleOption visible : visibleOptions(cat)) {
                GuiOptionEditor editor = visible.option.editor;
                if (editor != null) h += editor.getHeight() + 5;
            }
        }
        return h;
    }

    private int optionContentHeight() {
        return Math.max(0, computeOptionHeight() - 5);
    }


    @Override
    public boolean capturesEscape() {
        if (searchField.getFocus()) return true;

        String category = getSelectedCategory();
        if (category == null || !getCurrentConfigEditing().containsKey(category)) return false;

        ConfigProcessor.ProcessedCategory cat = getCurrentConfigEditing().get(category);
        if (cat == null) return false;

        for (VisibleOption visible : visibleOptions(cat)) {
            if (visible.option.editor != null && visible.option.editor.capturesEscape()) return true;
        }
        return false;
    }

    public boolean keyboardInput() {
        return keyboardInput(
                KeyboardCompat.getEventCharacter(),
                KeyboardCompat.getEventKey());
    }

    private char lastKeyChar = 0;
    private int lastKeyCode = 0;
    private boolean lastKeyPressed = false;

    public boolean keyboardInput(char typedChar, int keyCode) {
        lastKeyChar = typedChar;
        lastKeyCode = keyCode;
        lastKeyPressed = true;
        int scaleFactor3 = GuiScreenUtils.getScaleFactor();
        int width = GuiScreenUtils.getScaledWindowWidth();

        int xSize = Math.min(width - 100 / scaleFactor3, MAX_WIDTH);

        int adjScaleFactor = Math.max(2, scaleFactor3);

        int innerPadding = 20 / adjScaleFactor;
        int innerWidth = xSize - RIGHT_PANEL_OFFSET - RIGHT_PANEL_GAP - innerPadding * 2;

        boolean searchFocused = searchField.getFocus();

        if (KeybindHelper.isEscapeKey(keyCode)) {
            if (searchField.getFocus()) {
                searchField.setFocus(false);
                return true;
            }
        }

        if (lastKeyPressed) {
            String old = searchField.getText();
            searchField.keyTyped(lastKeyChar, lastKeyCode);
            searchField.setText(MinecraftCompat.getFontRenderer().trimStringToWidth(searchField.getText(), innerWidth / 2 - 20));

            if (!searchField.getText().equals(old)) search();
        }

        if (!searchFocused && getSelectedCategory() != null && getCurrentConfigEditing().containsKey(getSelectedCategory())) {
            ConfigProcessor.ProcessedCategory cat = getCurrentConfigEditing().get(getSelectedCategory());
            for (VisibleOption visible : visibleOptions(cat)) {
                GuiOptionEditor editor = visible.option.editor;
                if (editor == null) continue;
                if (editor.keyboardInput(lastKeyChar, lastKeyCode)) return true;
            }
        }

        return true;
    }

    private void handleKeyboardPresses() {
        LerpingInteger target = lastMouseX < keyboardScrollXCutoff ? categoryScroll : optionsScroll;
        if (KeyboardCompat.isKeyDown(Keyboard.KEY_DOWN)) {
            target.setTimeToReachTarget(50);
            target.resetTimer();
            target.setTarget(target.getTarget() + 5);
        } else if (KeyboardCompat.isKeyDown(Keyboard.KEY_UP)) {
            target.setTimeToReachTarget(50);
            target.resetTimer();
            if (target.getTarget() >= 0) target.setTarget(target.getTarget() - 5);
        }

        if (searchField.getFocus()) {
            int heldKey = 0;
            if (KeyboardCompat.isKeyDown(Keyboard.KEY_BACK)) heldKey = Keyboard.KEY_BACK;
            else if (KeyboardCompat.isKeyDown(Keyboard.KEY_DELETE)) heldKey = Keyboard.KEY_DELETE;

            if (heldKey != 0) {
                long now = System.currentTimeMillis();
                if (searchRepeatKey != heldKey) {
                    searchRepeatKey = heldKey;
                    searchRepeatStart = now;
                    searchRepeatLast = now;
                } else if (now - searchRepeatStart >= SEARCH_REPEAT_DELAY_MS && now - searchRepeatLast >= SEARCH_REPEAT_RATE_MS) {
                    searchRepeatLast = now;
                    String old = searchField.getText();
                    searchField.keyTyped((char) 0, heldKey);
                    if (!searchField.getText().equals(old)) search();
                }
            } else {
                searchRepeatKey = 0;
            }
        }
    }

    private void handleDragScroll(int mouseX, int mouseY) {
        if (isDraggingOptionsScroll) {
            if (MouseCompat.isButtonDown(0)) {
                int sh = GuiScreenUtils.getScaledWindowHeight();
                int sf = GuiScreenUtils.getScaleFactor();
                int ySize = Math.min(sh - 100 / sf, 400);
                int y = (sh - ySize) / 2;
                int adjScaleFactor = Math.max(2, sf);
                int innerPadding = 20 / adjScaleFactor;
                int innerTop = y + 49 + innerPadding;
                int innerBottom = y + ySize - 5 - innerPadding;
                int dist = innerBottom - innerTop - 12;
                float visibleHeight = innerBottom - innerTop - 2;
                float totalContent = visibleHeight / Math.max(0.01f, optionsBarend - optionsBarStart);
                int newScroll = draggedScroll(dragScrollStartValue, mouseY, dragMouseStartY, dist, visibleHeight, totalContent);
                optionsScroll.setValue(newScroll);
                optionsScroll.setTarget(newScroll);
            } else {
                isDraggingOptionsScroll = false;
            }
        }
        if (isDraggingCategoryScroll) {
            if (MouseCompat.isButtonDown(0)) {
                int sw = GuiScreenUtils.getScaledWindowWidth();
                int sh = GuiScreenUtils.getScaledWindowHeight();
                int sf = GuiScreenUtils.getScaleFactor();
                int xSize = Math.min(sw - 100 / sf, MAX_WIDTH);
                int ySize = Math.min(sh - 100 / sf, 400);
                int x = (sw - xSize) / 2;
                int y = (sh - ySize) / 2;
                int adjScaleFactor = Math.max(2, sf);
                int innerPadding = 20 / adjScaleFactor;
                int innerTop = y + 49 + innerPadding;
                int innerBottom = y + ySize - 5 - innerPadding;
                int innerLeft = x + RIGHT_PANEL_OFFSET + innerPadding;
                keyboardScrollXCutoff = innerLeft - 10;
                int catBarStartX = x + innerPadding + 7;
                int catBarEndX = x + innerPadding + 12;

                if (mouseX >= catBarStartX && mouseX <= catBarEndX) {
                    int dist = innerBottom - innerTop - 12;
                    float visibleHeight = innerBottom - innerTop - 2;
                    float totalContent = visibleHeight / Math.max(0.01f, categoryBarSize);
                    int newScroll = draggedScroll(dragScrollStartValue, mouseY, dragMouseStartY, dist, visibleHeight, totalContent);
                    categoryScroll.setValue(newScroll);
                    categoryScroll.setTarget(newScroll);
                }
            } else {
                isDraggingCategoryScroll = false;
            }
        }
    }

    @FunctionalInterface
    private interface OptionCallback {
        boolean apply(GuiOptionEditor editor, int x, int y, int width);
    }
}
