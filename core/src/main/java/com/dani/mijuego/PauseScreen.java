// ======================= PauseScreen.java (con sonido mp3 usando Music) =======================
package com.dani.mijuego;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

public class PauseScreen implements Screen {

    private final Main game;
    private final Screen previous;

    private SpriteBatch batch;
    private OrthographicCamera cam;
    private Viewport viewport;

    private Texture menuTex;

    private BitmapFont fillFont;
    private BitmapFont outlineFont;
    private GlyphLayout layout;

    private static final float VW = 720f;
    private static final float VH = 1280f;

    private Rectangle btnContinuar, btnAjustes, btnReiniciar, btnSalir;

    // ===== Hover / animación de escala =====
    private static final float BASE_SCALE = 3.0f;
    private static final float HOVER_SCALE = 3.35f;
    private static final float SCALE_SPEED = 12f;

    private float sContinuar = BASE_SCALE;
    private float sAjustes = BASE_SCALE;
    private float sReiniciar = BASE_SCALE;
    private float sSalir = BASE_SCALE;

    private Rectangle hoveredBtn = null;
    private final Vector3 tmp = new Vector3();

    // ===== SONIDO CLICK (MP3 con Music) =====
    private static final String CLICK_MUSIC_PATH = "audio/select-button-ui-395763.mp3";
    private Music clickMusic;
    private boolean soundOn = true;
    // =======================================

    public PauseScreen(Main game, Screen previous) {
        this.game = game;
        this.previous = previous;
    }

    private void playClick() {
        if (!soundOn || clickMusic == null) return;
        clickMusic.stop();   // para que suene desde el principio aunque pulses rápido
        clickMusic.play();
    }

    private void layoutButtons() {
        float w = 520f;
        float h = 120f;
        float x = (VW - w) / 2f;

        btnContinuar = new Rectangle(x, 1045, w, h);
        btnAjustes   = new Rectangle(x, 845,  w, h);
        btnReiniciar = new Rectangle(x, 635,  w, h);
        btnSalir     = new Rectangle(x, 435,  w, h);
    }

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

    private void drawCenteredOutlined(String text, Rectangle r, float scale) {
        if (r == null) return;

        outlineFont.getData().setScale(scale);
        fillFont.getData().setScale(scale);

        fillFont.setColor(1f, 1f, 1f, 1f);
        outlineFont.setColor(0f, 0f, 0f, 1f);

        layout.setText(fillFont, text);
        float tx = r.x + (r.width - layout.width) / 2f;
        float ty = r.y + (r.height + layout.height) / 2f;

        drawOutlinedText(outlineFont, fillFont, text, tx, ty, 3.0f);

        outlineFont.getData().setScale(1f);
        fillFont.getData().setScale(1f);
    }

    private void updateHoverFromScreen(int screenX, int screenY) {
        tmp.set(screenX, screenY, 0);
        viewport.unproject(tmp);

        float worldW = viewport.getWorldWidth();
        float worldH = viewport.getWorldHeight();

        float visibleLeft   = cam.position.x - worldW / 2f;
        float visibleBottom = cam.position.y - worldH / 2f;

        float hudX = tmp.x - visibleLeft;
        float hudY = tmp.y - visibleBottom;

        hoveredBtn = null;
        if (btnContinuar != null && btnContinuar.contains(hudX, hudY)) hoveredBtn = btnContinuar;
        else if (btnAjustes != null && btnAjustes.contains(hudX, hudY)) hoveredBtn = btnAjustes;
        else if (btnReiniciar != null && btnReiniciar.contains(hudX, hudY)) hoveredBtn = btnReiniciar;
        else if (btnSalir != null && btnSalir.contains(hudX, hudY)) hoveredBtn = btnSalir;
    }

    @Override
    public void show() {
        batch = new SpriteBatch();
        cam = new OrthographicCamera();

        viewport = new ExtendViewport(VW, VH, cam);
        viewport.apply(true);

        cam.position.set(VW / 2f, VH / 2f, 0);
        cam.update();

        fillFont = new BitmapFont();
        outlineFont = new BitmapFont();
        layout = new GlyphLayout();

        fillFont.setColor(Color.WHITE);
        outlineFont.setColor(Color.BLACK);

        menuTex = game.assets.get(Assets.MENU, Texture.class);

        // Cargar el mp3 como Music (más compatible que Sound con mp3)
        if (Gdx.files.internal(CLICK_MUSIC_PATH).exists()) {
            clickMusic = Gdx.audio.newMusic(Gdx.files.internal(CLICK_MUSIC_PATH));
            clickMusic.setLooping(false);
            clickMusic.setVolume(1f);
        } else {
            Gdx.app.error("AUDIO", "NO EXISTE: " + CLICK_MUSIC_PATH);
        }

        Gdx.input.setCatchKey(Input.Keys.BACK, true);

        layoutButtons();

        Gdx.input.setInputProcessor(new InputAdapter() {

            @Override
            public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.BACK) {
                    playClick();
                    if (previous != null) game.setScreen(previous);
                    else game.setScreen(new MenuScreen(game));
                    return true;
                }
                return false;
            }

            @Override
            public boolean mouseMoved(int screenX, int screenY) {
                updateHoverFromScreen(screenX, screenY);
                return false;
            }

            @Override
            public boolean touchDragged(int screenX, int screenY, int pointer) {
                updateHoverFromScreen(screenX, screenY);
                return true;
            }

            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                updateHoverFromScreen(screenX, screenY);

                tmp.set(screenX, screenY, 0);
                viewport.unproject(tmp);

                float worldW = viewport.getWorldWidth();
                float worldH = viewport.getWorldHeight();

                float visibleLeft   = cam.position.x - worldW / 2f;
                float visibleBottom = cam.position.y - worldH / 2f;

                float hudX = tmp.x - visibleLeft;
                float hudY = tmp.y - visibleBottom;

                if (btnContinuar != null && btnContinuar.contains(hudX, hudY)) {
                    playClick();
                    if (previous != null) game.setScreen(previous);
                    else game.setScreen(new MenuScreen(game));
                    return true;
                }

                if (btnAjustes != null && btnAjustes.contains(hudX, hudY)) {
                    playClick();
                    game.setScreen(new OptionsScreen(game, PauseScreen.this));
                    return true;
                }

                if (btnReiniciar != null && btnReiniciar.contains(hudX, hudY)) {
                    playClick();
                    game.setScreen(new GameScreen(game));
                    return true;
                }

                if (btnSalir != null && btnSalir.contains(hudX, hudY)) {
                    playClick();
                    game.setScreen(new MenuScreen(game));
                    return true;
                }

                return true;
            }

            @Override
            public boolean touchUp(int screenX, int screenY, int pointer, int button) {
                hoveredBtn = null;
                return true;
            }
        });
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0, 0, 0, 1);

        viewport.apply();
        batch.setProjectionMatrix(cam.combined);

        float w = viewport.getWorldWidth();
        float h = viewport.getWorldHeight();

        float t = 1f - (float)Math.exp(-SCALE_SPEED * delta);
        sContinuar = MathUtils.lerp(sContinuar, (hoveredBtn == btnContinuar) ? HOVER_SCALE : BASE_SCALE, t);
        sAjustes   = MathUtils.lerp(sAjustes,   (hoveredBtn == btnAjustes)   ? HOVER_SCALE : BASE_SCALE, t);
        sReiniciar = MathUtils.lerp(sReiniciar, (hoveredBtn == btnReiniciar) ? HOVER_SCALE : BASE_SCALE, t);
        sSalir     = MathUtils.lerp(sSalir,     (hoveredBtn == btnSalir)     ? HOVER_SCALE : BASE_SCALE, t);

        batch.begin();

        batch.draw(
            menuTex,
            cam.position.x - w / 2f,
            cam.position.y - h / 2f,
            w,
            h
        );

        drawCenteredOutlined("CONTINUAR", btnContinuar, sContinuar);
        drawCenteredOutlined("AJUSTES", btnAjustes, sAjustes);
        drawCenteredOutlined("VOLVER A EMPEZAR", btnReiniciar, sReiniciar);
        drawCenteredOutlined("SALIR", btnSalir, sSalir);

        batch.end();
    }

    @Override public void resize(int width, int height) { viewport.update(width, height, true); }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        if (batch != null) batch.dispose();
        if (fillFont != null) fillFont.dispose();
        if (outlineFont != null) outlineFont.dispose();
        if (clickMusic != null) clickMusic.dispose();
        // menuTex NO dispose: lo gestiona Assets/AssetManager
    }
}
