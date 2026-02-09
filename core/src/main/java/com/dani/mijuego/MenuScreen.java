package com.dani.mijuego;

import com.badlogic.gdx.Gdx;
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

public class MenuScreen implements Screen {

    private final Main game;

    private SpriteBatch batch;
    private OrthographicCamera cam;
    private Viewport viewport;

    private Texture menuTex;

    private BitmapFont fillFont;
    private BitmapFont outlineFont;
    private GlyphLayout layout;

    private static final float VW = 720f;
    private static final float VH = 1280f;

    private Rectangle btnJugar, btnRecords, btnOpciones, btnCreditos;

    // ===== Hover / animación =====
    private static final float BASE_SCALE = 3.0f;
    private static final float HOVER_SCALE = 3.35f;
    private static final float SCALE_SPEED = 12f;

    private float sJugar = BASE_SCALE;
    private float sRecords = BASE_SCALE;
    private float sOpciones = BASE_SCALE;
    private float sCreditos = BASE_SCALE;

    private Rectangle hoveredBtn = null;
    private final Vector3 tmp = new Vector3();

    // ===== SONIDO CLICK =====
    private static final String CLICK_MUSIC_PATH = "audio/select-button-ui-395763.mp3";
    private Music clickMusic;
    private boolean soundOn = true;
    // ========================

    public MenuScreen(Main game) {
        this.game = game;
    }

    private void playClick() {
        if (!soundOn || clickMusic == null) return;
        clickMusic.stop();
        clickMusic.play();
    }

    private void layoutButtons() {
        float w = 520f;
        float h = 120f;
        float x = (VW - w) / 2f;

        btnJugar    = new Rectangle(x, 1045, w, h);
        btnRecords  = new Rectangle(x, 845,  w, h);
        btnOpciones = new Rectangle(x, 635,  w, h);
        btnCreditos = new Rectangle(x, 435,  w, h);
    }

    private void drawOutlinedText(BitmapFont outline, BitmapFont fill,
                                  String text, float x, float y, float p) {

        outline.draw(batch, text, x - p, y);
        outline.draw(batch, text, x + p, y);
        outline.draw(batch, text, x, y - p);
        outline.draw(batch, text, x, y + p);

        outline.draw(batch, text, x - p, y - p);
        outline.draw(batch, text, x + p, y - p);
        outline.draw(batch, text, x - p, y + p);
        outline.draw(batch, text, x + p, y + p);

        fill.draw(batch, text, x, y);
    }

    private void drawCenteredOutlined(String text, Rectangle r, float scale) {
        outlineFont.getData().setScale(scale);
        fillFont.getData().setScale(scale);

        fillFont.setColor(Color.WHITE);
        outlineFont.setColor(Color.BLACK);

        layout.setText(fillFont, text);
        float x = r.x + (r.width - layout.width) / 2f;
        float y = r.y + (r.height + layout.height) / 2f;

        drawOutlinedText(outlineFont, fillFont, text, x, y, 3f);

        outlineFont.getData().setScale(1f);
        fillFont.getData().setScale(1f);
    }

    private void updateHover(int screenX, int screenY) {
        tmp.set(screenX, screenY, 0);
        viewport.unproject(tmp);

        hoveredBtn = null;
        if (btnJugar.contains(tmp.x, tmp.y)) hoveredBtn = btnJugar;
        else if (btnRecords.contains(tmp.x, tmp.y)) hoveredBtn = btnRecords;
        else if (btnOpciones.contains(tmp.x, tmp.y)) hoveredBtn = btnOpciones;
        else if (btnCreditos.contains(tmp.x, tmp.y)) hoveredBtn = btnCreditos;
    }

    @Override
    public void show() {
        batch = new SpriteBatch();
        cam = new OrthographicCamera();

        viewport = new ExtendViewport(VW, VH, cam);
        viewport.apply(true);

        cam.position.set(VW / 2f, VH / 2f, 0);
        cam.update();

        menuTex = game.assets.get(Assets.MENU, Texture.class);

        fillFont = new BitmapFont();
        outlineFont = new BitmapFont();
        layout = new GlyphLayout();

        fillFont.setColor(Color.WHITE);
        outlineFont.setColor(Color.BLACK);

        // Sonido
        if (Gdx.files.internal(CLICK_MUSIC_PATH).exists()) {
            clickMusic = Gdx.audio.newMusic(Gdx.files.internal(CLICK_MUSIC_PATH));
            clickMusic.setLooping(false);
            clickMusic.setVolume(1f);
        }

        layoutButtons();

        Gdx.input.setInputProcessor(new InputAdapter() {

            @Override
            public boolean mouseMoved(int x, int y) {
                updateHover(x, y);
                return false;
            }

            @Override
            public boolean touchDragged(int x, int y, int p) {
                updateHover(x, y);
                return true;
            }

            @Override
            public boolean touchDown(int x, int y, int p, int b) {
                updateHover(x, y);

                if (btnJugar.contains(tmp.x, tmp.y)) {
                    playClick();
                    game.setScreen(new GameScreen(game));
                } else if (btnRecords.contains(tmp.x, tmp.y)) {
                    playClick();
                    game.setScreen(new RecordsScreen(game));
                } else if (btnOpciones.contains(tmp.x, tmp.y)) {
                    playClick();
                    game.setScreen(new OptionsScreen(game));
                } else if (btnCreditos.contains(tmp.x, tmp.y)) {
                    playClick();
                    game.setScreen(new CreditsScreen(game));
                }
                return true;
            }

            @Override
            public boolean touchUp(int x, int y, int p, int b) {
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

        float t = 1f - (float)Math.exp(-SCALE_SPEED * delta);
        sJugar    = MathUtils.lerp(sJugar,    hoveredBtn == btnJugar    ? HOVER_SCALE : BASE_SCALE, t);
        sRecords  = MathUtils.lerp(sRecords,  hoveredBtn == btnRecords  ? HOVER_SCALE : BASE_SCALE, t);
        sOpciones = MathUtils.lerp(sOpciones, hoveredBtn == btnOpciones ? HOVER_SCALE : BASE_SCALE, t);
        sCreditos = MathUtils.lerp(sCreditos, hoveredBtn == btnCreditos ? HOVER_SCALE : BASE_SCALE, t);

        float w = viewport.getWorldWidth();
        float h = viewport.getWorldHeight();

        batch.begin();

        batch.draw(menuTex,
            cam.position.x - w / 2f,
            cam.position.y - h / 2f,
            w, h);

        drawCenteredOutlined("JUGAR",    btnJugar,    sJugar);
        drawCenteredOutlined("RÉCORDS",  btnRecords,  sRecords);
        drawCenteredOutlined("OPCIONES", btnOpciones, sOpciones);
        drawCenteredOutlined("CRÉDITOS", btnCreditos, sCreditos);

        batch.end();
    }

    @Override public void resize(int w, int h) { viewport.update(w, h, true); }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        if (batch != null) batch.dispose();
        if (fillFont != null) fillFont.dispose();
        if (outlineFont != null) outlineFont.dispose();
        if (clickMusic != null) clickMusic.dispose();
    }
}
