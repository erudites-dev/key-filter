package dev.erudites.mods.keyfilter.client.gui;

import com.mojang.blaze3d.platform.InputConstants;
import dev.erudites.mods.keyfilter.client.config.KeyFilterConfig;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.Set;

public class FilteredKeysConfigScreen extends Screen {

    private static final int FOOTER_BTN_WIDTH = 100;
    private static final int FOOTER_BTN_SPACING = 8;
    private static final int CONFLICT_CHECK_BTN_WIDTH = 130;
    private static final int HEADER_PADDING = 8;

    private final Screen lastScreen;
    public final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
    private HiddenKeysList list;
    private Button resetLockedButton;
    private Button resetHiddenButton;
    private Button resetDisabledButton;

    @Nullable
    public KeyMapping selectedKey;

    public FilteredKeysConfigScreen(Screen lastScreen) {
        super(Component.translatable("gui.keyfilter.config.title"));
        this.lastScreen = lastScreen;
    }

    @Override
    protected void init() {
        this.layout.addTitleHeader(this.title, this.font);
        this.layout.addToHeader(Button.builder(conflictCheckMessage(), button -> {
            KeyFilterConfig config = KeyFilterConfig.get();
            config.checkKeyConflicts = !config.checkKeyConflicts;
            button.setMessage(conflictCheckMessage());
            KeyFilterConfig.save();
        }).width(CONFLICT_CHECK_BTN_WIDTH).build(), settings -> settings
            .alignHorizontallyRight()
            .alignVerticallyBottom()
            .paddingRight(HEADER_PADDING)
            .paddingBottom(6));
        this.list = this.layout.addToContents(new HiddenKeysList(this.minecraft, this));
        LinearLayout footer = this.layout.addToFooter(LinearLayout.horizontal().spacing(FOOTER_BTN_SPACING));
        this.resetLockedButton = footer.addChild(Button.builder(
            Component.translatable("gui.keyfilter.button.reset_locked"),
            _ -> this.resetSet(KeyFilterConfig.get().lockedKeys)
        ).width(FOOTER_BTN_WIDTH).build());
        this.resetHiddenButton = footer.addChild(Button.builder(
            Component.translatable("gui.keyfilter.button.reset_hidden"),
            _ -> this.resetSet(KeyFilterConfig.get().hiddenKeys)
        ).width(FOOTER_BTN_WIDTH).build());
        this.resetDisabledButton = footer.addChild(Button.builder(
            Component.translatable("gui.keyfilter.button.reset_disabled"),
            _ -> this.resetSet(KeyFilterConfig.get().disabledKeys)
        ).width(FOOTER_BTN_WIDTH).build());
        footer.addChild(Button.builder(
            CommonComponents.GUI_DONE,
            _ -> this.minecraft.gui.setScreen(this.lastScreen)
        ).width(FOOTER_BTN_WIDTH).build());
        this.layout.visitWidgets(this::addRenderableWidget);
        this.repositionElements();
    }

    private static Component conflictCheckMessage() {
        return Component.translatable("gui.keyfilter.button.check_key_conflicts", Component.translatable(
            KeyFilterConfig.get().checkKeyConflicts
                ? "options.on"
                : "options.off"
        ));
    }

    private void resetSet(Set<String> set) {
        set.clear();
        KeyFilterConfig.save();
        this.minecraft.gui.setScreen(new FilteredKeysConfigScreen(this.lastScreen));
    }

    @Override
    protected void repositionElements() {
        boolean narrowHeader = this.width < this.font.width(this.title)
            + 2 * (CONFLICT_CHECK_BTN_WIDTH + HEADER_PADDING * 2);
        this.layout.setHeaderHeight(narrowHeader ? 60 : HeaderAndFooterLayout.DEFAULT_HEADER_AND_FOOTER_HEIGHT);
        this.layout.arrangeElements();
        if (this.list != null) {
            this.list.updateSize(this.width, this.layout);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        KeyFilterConfig config = KeyFilterConfig.get();
        this.resetLockedButton.active = !config.lockedKeys.isEmpty();
        this.resetHiddenButton.active = !config.hiddenKeys.isEmpty();
        this.resetDisabledButton.active = !config.disabledKeys.isEmpty();
        super.extractRenderState(graphics, mouseX, mouseY, a);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (this.selectedKey != null) {
            if (event.isEscape()) {
                this.selectedKey.setKey(InputConstants.UNKNOWN);
            } else {
                this.selectedKey.setKey(InputConstants.getKey(event));
            }
            this.selectedKey = null;
            KeyMapping.resetMapping();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (this.selectedKey != null) {
            this.selectedKey.setKey(InputConstants.Type.MOUSE.getOrCreate(event.button()));
            this.selectedKey = null;
            KeyMapping.resetMapping();
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }
}
