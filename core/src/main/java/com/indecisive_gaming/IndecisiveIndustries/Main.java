package com.indecisive_gaming.IndecisiveIndustries;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Align;

import java.util.ArrayList;
import java.util.List;

/** Shared libGDX game implementation for the first Indecisive Industries prototype. */
public class Main extends ApplicationAdapter {
    private static final Color BACKGROUND = new Color(0.08f, 0.09f, 0.11f, 1f);
    private static final Color HEADER = new Color(0.11f, 0.13f, 0.16f, 1f);
    private static final Color CARD = new Color(0.17f, 0.19f, 0.22f, 1f);
    private static final Color CARD_ALT = new Color(0.13f, 0.16f, 0.20f, 1f);
    private static final Color BUTTON = new Color(0.11f, 0.43f, 0.47f, 1f);
    private static final Color BUTTON_DISABLED = new Color(0.29f, 0.31f, 0.34f, 1f);
    private static final Color TEXT = new Color(0.92f, 0.94f, 0.92f, 1f);
    private static final Color MUTED = new Color(0.67f, 0.71f, 0.72f, 1f);
    private static final Color ACCENT = new Color(0.93f, 0.74f, 0.32f, 1f);

    private final GameState game = new GameState();
    private final GlyphLayout layout = new GlyphLayout();
    private final List<UiButton> buttons = new ArrayList<>();

    private SpriteBatch batch;
    private ShapeRenderer shapes;
    private BitmapFont font;
    private float scrollY;
    private float contentHeight;
    private int lastDragY;
    private boolean dragged;

    @Override
    public void create() {
        batch = new SpriteBatch();
        shapes = new ShapeRenderer();
        font = new BitmapFont();
        font.getData().setScale(1.15f);

        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                lastDragY = screenY;
                dragged = false;
                return true;
            }

            @Override
            public boolean touchDragged(int screenX, int screenY, int pointer) {
                int delta = screenY - lastDragY;
                if (Math.abs(delta) > 2) {
                    dragged = true;
                }
                scrollY = clampScroll(scrollY + delta);
                lastDragY = screenY;
                return true;
            }

            @Override
            public boolean touchUp(int screenX, int screenY, int pointer, int button) {
                if (!dragged) {
                    float y = Gdx.graphics.getHeight() - screenY;
                    for (UiButton uiButton : buttons) {
                        if (uiButton.bounds.contains(screenX, y) && uiButton.enabled) {
                            uiButton.action.run();
                            return true;
                        }
                    }
                }
                return true;
            }

            @Override
            public boolean scrolled(float amountX, float amountY) {
                scrollY = clampScroll(scrollY + amountY * 42f);
                return true;
            }
        });
    }

    @Override
    public void render() {
        game.update(Math.min(Gdx.graphics.getDeltaTime(), 0.25f));

        Gdx.gl.glClearColor(BACKGROUND.r, BACKGROUND.g, BACKGROUND.b, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        buttons.clear();
        drawInterface();
    }

    private void drawInterface() {
        int width = Gdx.graphics.getWidth();
        int height = Gdx.graphics.getHeight();
        float margin = width < 520 ? 14f : 28f;
        float contentWidth = width - margin * 2f;
        float headerHeight = 86f;
        float y = 0f;

        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(HEADER);
        shapes.rect(0, height - headerHeight, width, headerHeight);
        shapes.end();

        batch.begin();
        drawText("Indecisive Industries", margin, height - 20f, contentWidth * 0.64f, TEXT, 1.05f, Align.left);
        drawText("Credits: " + format(game.credits), margin, height - 52f, contentWidth, ACCENT, 1f, Align.left);
        drawText("Corporate strategy: yes.", margin, height - 74f, contentWidth, MUTED, 0.78f, Align.left);
        batch.end();

        y += 18f;
        y = drawResourceSummary(margin, y, contentWidth, headerHeight);
        y += 14f;
        for (Department department : game.departments) {
            y = drawDepartmentCard(department, margin, y, contentWidth, headerHeight);
            y += 14f;
        }
        contentHeight = y + 24f;
        scrollY = clampScroll(scrollY);
    }

    private float drawResourceSummary(float x, float y, float width, float headerHeight) {
        float cardHeight = 118f;
        float cardWidth = (width - 12f) / 2f;

        drawResourceCard(ResourceKind.ORE, x, y, cardWidth, cardHeight, headerHeight);
        drawResourceCard(ResourceKind.CROPS, x + cardWidth + 12f, y, cardWidth, cardHeight, headerHeight);
        y += cardHeight + 12f;
        drawResourceCard(ResourceKind.IDEAS, x, y, width, 94f, headerHeight);
        return y + 94f;
    }

    private void drawResourceCard(ResourceKind kind, float x, float y, float width, float height, float headerHeight) {
        float bottom = contentBottom(y, height, headerHeight);
        drawRect(x, bottom, width, height, CARD_ALT);

        batch.begin();
        drawText(kind.label, x + 12f, bottom + height - 16f, width - 24f, MUTED, 0.82f, Align.left);
        drawText(format(game.resource(kind).amount), x + 12f, bottom + height - 48f, width - 24f, TEXT, 1.08f, Align.left);
        if (kind == ResourceKind.ORE) {
            drawText("Rocks with invoices.", x + 12f, bottom + 23f, width - 24f, MUTED, 0.72f, Align.left);
        } else if (kind == ResourceKind.CROPS) {
            drawText("Vegetables, pending rebrand.", x + 12f, bottom + 23f, width - 24f, MUTED, 0.72f, Align.left);
        } else {
            drawText("Unlocked by thinking slowly.", x + 12f, bottom + 23f, width - 24f, MUTED, 0.72f, Align.left);
        }
        batch.end();
    }

    private float drawDepartmentCard(Department department, float x, float y, float width, float headerHeight) {
        float height = "research".equals(department.id) ? 302f : 266f;
        float bottom = contentBottom(y, height, headerHeight);
        drawRect(x, bottom, width, height, CARD);

        Resource resource = game.resource(department.resourceKind);
        batch.begin();
        drawText(department.name, x + 16f, bottom + height - 18f, width - 32f, TEXT, 1.1f, Align.left);
        drawText(department.flavor, x + 16f, bottom + height - 50f, width - 32f, MUTED, 0.78f, Align.left);
        drawText(department.resourceKind.label + ": " + format(resource.amount), x + 16f, bottom + height - 92f, width - 32f, TEXT, 0.92f, Align.left);
        drawText("Producing " + format(game.productionPerSecond(department)) + "/sec", x + 16f, bottom + height - 120f, width - 32f, ACCENT, 0.86f, Align.left);

        float bonusY = bottom + height - 150f;
        for (Bonus bonus : game.bonusesFor(department)) {
            Color color = bonus.active ? new Color(0.62f, 0.86f, 0.70f, 1f) : MUTED;
            String prefix = bonus.active ? "Active: " : "Locked: ";
            drawText(prefix + bonus.name + " - " + bonus.description, x + 16f, bonusY, width - 32f, color, 0.68f, Align.left);
            bonusY -= 20f;
        }
        batch.end();

        float buttonY = bottom + 18f;
        float buttonGap = 10f;
        float buttonHeight = 46f;
        float buttonWidth = department.creditValuePerResource > 0 ? (width - 42f) / 2f : width - 32f;
        drawButton(
            x + 16f,
            buttonY,
            buttonWidth,
            buttonHeight,
            department.upgrade.name + " | " + format(department.upgrade.currentCost()) + " cr",
            game.credits >= department.upgrade.currentCost(),
            () -> game.buyUpgrade(department)
        );

        if (department.creditValuePerResource > 0) {
            drawButton(
                x + 26f + buttonWidth,
                buttonY,
                buttonWidth,
                buttonHeight,
                "Sell " + department.resourceKind.label,
                resource.amount >= 1,
                () -> game.sellResource(department)
            );
        }

        if ("research".equals(department.id)) {
            drawButton(
                x + 16f,
                buttonY + buttonHeight + 10f,
                width - 32f,
                buttonHeight,
                "File Efficiency Memo | " + game.memoCost() + " ideas",
                game.resource(ResourceKind.IDEAS).amount >= game.memoCost(),
                game::buyEfficiencyMemo
            );
        }

        return y + height;
    }

    private void drawButton(float x, float y, float width, float height, String label, boolean enabled, Runnable action) {
        drawRect(x, y, width, height, enabled ? BUTTON : BUTTON_DISABLED);
        buttons.add(new UiButton(new Rectangle(x, y, width, height), enabled, action));

        batch.begin();
        drawText(label, x + 8f, y + height / 2f + 7f, width - 16f, TEXT, 0.72f, Align.center);
        batch.end();
    }

    private void drawRect(float x, float y, float width, float height, Color color) {
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(color);
        shapes.rect(x, y, width, height);
        shapes.end();
    }

    private void drawText(String text, float x, float y, float width, Color color, float scale, int align) {
        font.setColor(color);
        font.getData().setScale(scale);
        layout.setText(font, text, color, width, align, true);
        font.draw(batch, layout, x, y);
    }

    private float contentBottom(float contentY, float elementHeight, float headerHeight) {
        return Gdx.graphics.getHeight() - headerHeight - contentY + scrollY - elementHeight;
    }

    private float clampScroll(float value) {
        float visibleHeight = Math.max(1f, Gdx.graphics.getHeight() - 86f);
        float maxScroll = Math.max(0f, contentHeight - visibleHeight);
        return Math.max(0f, Math.min(value, maxScroll));
    }

    private String format(double value) {
        if (value < 10) {
            return String.format("%.1f", value);
        }
        if (value < 1000) {
            return String.format("%.0f", value);
        }
        if (value < 1_000_000) {
            return String.format("%.1fk", value / 1000.0);
        }
        return String.format("%.1fm", value / 1_000_000.0);
    }

    @Override
    public void dispose() {
        batch.dispose();
        shapes.dispose();
        font.dispose();
    }

    private static final class UiButton {
        final Rectangle bounds;
        final boolean enabled;
        final Runnable action;

        UiButton(Rectangle bounds, boolean enabled, Runnable action) {
            this.bounds = bounds;
            this.enabled = enabled;
            this.action = action;
        }
    }
}
