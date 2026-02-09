package com.dani.mijuego;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.ScreenUtils;

public class SplashScreen implements Screen {

    private final Main game;
    private SpriteBatch batch;
    private OrthographicCamera cam;
    private Texture fondo;

    // ===== Texto estilo arcade =====
    private BitmapFont fillFont;     // relleno
    private BitmapFont outlineFont;  // borde
    private GlyphLayout layout;
    private float animTime = 0f;
    private static final float VW = 720f;
    private static final float VH = 1280f;

    public SplashScreen(Main game) {
        this.game = game;
    }

    @Override
    public void show() {
        batch = new SpriteBatch();
        cam = new OrthographicCamera();
        cam.setToOrtho(false, VW, VH);

        fondo = game.assets.get(Assets.FONDO_TRABAJO, Texture.class);

        // ===== Fuentes para "PULSE PARA CONTINUAR" =====
        fillFont = new BitmapFont();
        outlineFont = new BitmapFont();
        layout = new GlyphLayout();

        // Texto blanco
        fillFont.setColor(1f, 1f, 1f, 1f);

        // Borde azul
        outlineFont.setColor(0f, 0f, 1f, 1f);

        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean touchDown(int x, int y, int p, int b) {
                game.setScreen(new MenuScreen(game));
                return true;
            }
        });
    }

    // Dibuja texto con borde
    private void drawOutlinedText(BitmapFont outline, BitmapFont fill, String text,
                                  float x, float y, float outlinePx) {

        outline.draw(batch, text, x - outlinePx, y);
        outline.draw(batch, text, x + outlinePx, y);
        outline.draw(batch, text, x, y - outlinePx);
        outline.draw(batch, text, x, y + outlinePx);

        outline.draw(batch, text, x - outlinePx, y - outlinePx);
        outline.draw(batch, text, x + outlinePx, y - outlinePx);
        outline.draw(batch, text, x - outlinePx, y + outlinePx);
        outline.draw(batch, text, x + outlinePx, y + outlinePx);

        fill.draw(batch, text, x, y);
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0, 0, 0, 1);
        cam.update();
        batch.setProjectionMatrix(cam.combined);

        batch.begin();

        // Fondo
        batch.draw(fondo, 0, 0, VW, VH);

        animTime += delta;

        String msg = "TOCA PARA\n EMPEZAR";

        float alpha = 0.65f + 0.35f * MathUtils.sin(animTime * 4f);
        float scale = 2.6f + 0.10f * MathUtils.sin(animTime * 4f);

        outlineFont.getData().setScale(scale);
        fillFont.getData().setScale(scale);

        // Texto blanco
        fillFont.setColor(1f, 1f, 1f, 1f);

        // Borde azul
        outlineFont.setColor(0f, 0f, 1f, 1f);

        layout.setText(fillFont, msg);

        float x = (VW - layout.width) / 2f;
        float y = 200f; // altura desde abajo

        drawOutlinedText(outlineFont, fillFont, msg, x, y, 3.5f);

        // Reset
        outlineFont.setColor(Color.BLACK);
        fillFont.setColor(Color.WHITE);

        batch.end();
    }

    @Override public void resize(int w, int h) {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        if (batch != null) batch.dispose();
        if (fillFont != null) fillFont.dispose();
        if (outlineFont != null) outlineFont.dispose();
    }
}
