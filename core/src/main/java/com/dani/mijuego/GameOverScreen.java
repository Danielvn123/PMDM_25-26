package com.dani.mijuego;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

public class GameOverScreen implements Screen {

    private final Main game;
    private final int score;

    private SpriteBatch batch;
    private OrthographicCamera cam;
    private Viewport viewport;

    private Texture gameOverTex;

    // Estilo menú
    private BitmapFont fillFont;
    private BitmapFont outlineFont;
    private GlyphLayout layout;

    private Rectangle btnReplay = new Rectangle();

    // Rectángulo del botón dentro de la imagen
    private static final float BTN_UX = 174f / 585f;
    private static final float BTN_UY =  79f / 1024f;
    private static final float BTN_UW = 213f / 585f;
    private static final float BTN_UH =  56f / 1024f;

    // Posición del SCORE
    private static final float SCORE_UX = 0.50f;  // centro
    private static final float SCORE_UY1 = 0.86f; // "SCORE"
    private static final float SCORE_UY2 = 0.82f; // "15 m"

    private static final float VW = 720f;
    private static final float VH = 1280f;

    public GameOverScreen(Main game, int score) {
        this.game = game;
        this.score = score;
    }

    @Override
    public void show() {
        batch = new SpriteBatch();
        cam = new OrthographicCamera();
        viewport = new ExtendViewport(VW, VH, cam);
        viewport.apply(true);

        cam.position.set(VW / 2f, VH / 2f, 0);
        cam.update();

        gameOverTex = game.assets.get(Assets.GAMEOVER, Texture.class);

        fillFont = new BitmapFont();
        outlineFont = new BitmapFont();
        layout = new GlyphLayout();

        fillFont.setColor(Color.WHITE);
        outlineFont.setColor(Color.BLACK);

        Gdx.input.setCatchKey(Input.Keys.BACK, true);

        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.BACK) {
                    game.setScreen(new MenuScreen(game));
                    return true;
                }
                return false;
            }

            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                Vector3 v = new Vector3(screenX, screenY, 0);
                viewport.unproject(v);

                if (btnReplay.contains(v.x, v.y)) {
                    game.setScreen(new GameScreen(game));
                    return true;
                }
                return false;
            }
        });
    }

    // Igual estilo que MenuScreen
    private void drawOutlinedText(String text, float x, float y, float outlinePx) {
        outlineFont.draw(batch, text, x - outlinePx, y);
        outlineFont.draw(batch, text, x + outlinePx, y);
        outlineFont.draw(batch, text, x, y - outlinePx);
        outlineFont.draw(batch, text, x, y + outlinePx);

        outlineFont.draw(batch, text, x - outlinePx, y - outlinePx);
        outlineFont.draw(batch, text, x + outlinePx, y - outlinePx);
        outlineFont.draw(batch, text, x - outlinePx, y + outlinePx);
        outlineFont.draw(batch, text, x + outlinePx, y + outlinePx);

        fillFont.draw(batch, text, x, y);
    }

    private void drawCenteredOutlinedText(String text, float centerX, float centerY, float scale) {
        outlineFont.getData().setScale(scale);
        fillFont.getData().setScale(scale);

        layout.setText(fillFont, text);

        float x = centerX - layout.width / 2f;
        float y = centerY + layout.height / 2f;

        drawOutlinedText(text, x, y, 3f);

        outlineFont.getData().setScale(1f);
        fillFont.getData().setScale(1f);
    }

    private void drawCenteredOutlinedInRect(String text, Rectangle r, float scale) {
        outlineFont.getData().setScale(scale);
        fillFont.getData().setScale(scale);

        layout.setText(fillFont, text);

        float x = r.x + (r.width - layout.width) / 2f;
        float y = r.y + (r.height + layout.height) / 2f;

        drawOutlinedText(text, x, y, 3f);

        outlineFont.getData().setScale(1f);
        fillFont.getData().setScale(1f);
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0, 0, 0, 1);

        viewport.apply();
        batch.setProjectionMatrix(cam.combined);

        float w = viewport.getWorldWidth();
        float h = viewport.getWorldHeight();

        float x0 = cam.position.x - w / 2f;
        float y0 = cam.position.y - h / 2f;

        // Botón
        btnReplay.set(
            x0 + BTN_UX * w,
            y0 + BTN_UY * h,
            BTN_UW * w,
            BTN_UH * h
        );

        batch.begin();

        // Fondo
        batch.draw(gameOverTex, x0, y0, w, h);

        // SCORE COLOCADO
        float scoreCenterX = x0 + SCORE_UX * w;

        float yScore1 = y0 + SCORE_UY1 * h;
        float yScore2 = y0 + SCORE_UY2 * h;

        drawCenteredOutlinedText("SCORE", scoreCenterX, yScore1, 4.5f);
        drawCenteredOutlinedText(score + " m", scoreCenterX, yScore2, 4f);

        // REINICIAR dentro del botón
        drawCenteredOutlinedInRect("REINICIAR", btnReplay, 2.2f);

        batch.end();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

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
