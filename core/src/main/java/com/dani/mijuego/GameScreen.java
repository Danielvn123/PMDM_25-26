package com.dani.mijuego;

import com.badlogic.gdx.Application;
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
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

public class GameScreen implements Screen, SaveableGame {

    private final Main game;

    private SpriteBatch batch;
    private OrthographicCamera cam;
    private Viewport viewport;

    private BitmapFont font;
    private GlyphLayout layout;

    private BitmapFont startFillFont;
    private BitmapFont startOutlineFont;
    private float startAnimTime = 0f;

    private static final float VW = 1080f;
    private static final float VH = 1920f;

    private static final float PLAYER_W = 240f;
    private static final float PLAYER_H = 260f;

    private static final float PLATFORM_W = 280f;
    private static final float PLATFORM_H = 150f;

    private static final float STEP_Y = 300f;
    private static final float RUINAS_H = 1000f;

    private static final float GRAVITY = 1800f;
    private static final float JUMP_VEL = 1100f;

    private static final float MOVE_SPEED = 650f;
    private static final float DEAD_ZONE = 0.25f;
    private static final float SMOOTH = 0.12f;
    private float tiltFiltered = 0f;

    // ===== Knockback (empujón horizontal) =====
    private float knockbackX = 0f;
    private static final float KNOCKBACK_POWER = 900f;   // fuerza del empujón
    private static final float KNOCKBACK_DAMP  = 8f;     // cuánto se va apagando

    private Texture fondoRosa;
    private Texture fondoAzul;
    private Texture fondoAzulOscuro;

    private Texture plataformaRuinas;
    private Texture plataformaMedia;
    private Texture plataformaModerna;

    private Texture plataformaRotaTex;   // plataforma rota

    private Texture fondo;
    private Texture plataformaTex;

    private Texture ruinasTex;
    private Texture pIdle, pIzq, pDer, pActual;

    private int nivelVisual = 0;

    private Texture btnPauseTex;
    private Rectangle btnPause;

    private Texture scoreTex;

    private Rectangle player;
    private float velY = 0f;
    private boolean started = false;

    private Array<Platform> plataformas = new Array<>();
    private float nextY;

    private float maxY = 0;
    private int score = 0;

    private boolean ruinasDesactivadas = false;

    private float ruinasBaseY = 0f;
    private float ruinasAlpha = 1f;
    private boolean ruinasFading = false;

    // ===== Enemigos =====
    private Array<Enemy> enemies = new Array<>();
    private Texture enemyAzul;
    private Texture enemyVerde;
    private Texture enemyLila;

    private static final float ENEMY_SPAWN_CHANCE = 0.25f; // 25%
    private static final float ENEMY_W = 200f;
    private static final float ENEMY_H = 200f;

    private static final float RUINAS_PARALLAX = 0.35f;
    private static final float RUINAS_FADE_SPEED = 0.9f;

    private static final float MOVING_CHANCE = 0.30f;
    private static final float MOVING_SPEED_MIN = 120f;
    private static final float MOVING_SPEED_MAX = 260f;

    // ====== PLATAFORMAS ROMPIBLES ======
    private static final float BREAKABLE_CHANCE = 0.20f; // 20% rompibles
    private static final float BROKEN_LIFETIME = 0.18f;  // tiempo mostrando rota antes de eliminarla
    private static final String K_PLAT_BREAK = "platBreak_"; // save/load
    private static final String K_PLAT_BROKEN = "platBroken_";
    private static final String K_PLAT_BROKENT = "platBrokenT_";

    // ====== SAVE KEYS ======
    private static final String PREFS_NAME = "savegame";
    private static final String K_HAS_SAVE = "hasSave";
    private static final String K_STARTED = "started";
    private static final String K_SCORE = "score";
    private static final String K_MAXY = "maxY";
    private static final String K_VELY = "velY";
    private static final String K_NIVEL = "nivelVisual";
    private static final String K_PLAYERX = "playerX";
    private static final String K_PLAYERY = "playerY";
    private static final String K_CAMX = "camX";
    private static final String K_CAMY = "camY";
    private static final String K_NEXTY = "nextY";

    private static final String K_RUINAS_BASEY = "ruinasBaseY";
    private static final String K_RUINAS_ALPHA = "ruinasAlpha";
    private static final String K_RUINAS_FADING = "ruinasFading";
    private static final String K_RUINAS_OFF = "ruinasOff";

    private static final String K_PLAT_COUNT = "platCount";
    private static final String K_PLAT_X = "platX_";
    private static final String K_PLAT_Y = "platY_";
    private static final String K_PLAT_MOV = "platMov_";
    private static final String K_PLAT_SPD = "platSpd_";
    private static final String K_PLAT_DIR = "platDir_";

    // ===== SONIDO SALTO / PLATAFORMA =====
    private static final String LAND_MUSIC_PATH = "audio/bar-increase-cartoon-funny-jump-384919.mp3";
    private Music landMusic;

    private static class Platform {
        Rectangle rect;
        boolean moving;
        float speed;
        int dir;

        boolean breakable;   // se rompe al pisarla
        boolean broken;      // ya está rota
        float brokenTime;    // tiempo desde que se rompió

        Platform(Rectangle rect, boolean moving, float speed, boolean breakable) {
            this.rect = rect;
            this.moving = moving;
            this.speed = speed;
            this.breakable = breakable;
            this.broken = false;
            this.brokenTime = 0f;
            this.dir = MathUtils.randomBoolean() ? 1 : -1;
        }
    }

    private static class Enemy {
        enum Type { AZUL, VERDE, LILA }

        Texture texture;
        Rectangle bounds;
        Type type;

        Enemy(Texture texture, float x, float y, Type type) {
            this.texture = texture;
            this.type = type;
            this.bounds = new Rectangle(x, y, ENEMY_W, ENEMY_H);
        }
    }

    // para que CONTINUAR no reinicie
    private boolean initialized = false;

    public GameScreen(Main game) {
        this.game = game;
    }

    private void playLand() {
        if (landMusic == null) return;
        landMusic.stop();
        landMusic.play();
    }

    private void pushPlayer(Enemy.Type type) {
        if (type == Enemy.Type.AZUL)  knockbackX = +KNOCKBACK_POWER;
        if (type == Enemy.Type.VERDE) knockbackX = -KNOCKBACK_POWER;
        if (type == Enemy.Type.LILA)  velY = -600f;
    }

    @Override
    public void show() {

        // Si vuelves de PauseScreen, show() se llama otra vez -> NO reiniciar mundo.
        if (!initialized) {

            batch = new SpriteBatch();
            cam = new OrthographicCamera();

            viewport = new ExtendViewport(VW, VH, cam);
            viewport.apply(true);

            cam.position.set(VW / 2f, VH / 2f, 0);
            cam.update();

            font = new BitmapFont();
            layout = new GlyphLayout();

            startFillFont = new BitmapFont();
            startOutlineFont = new BitmapFont();
            startFillFont.setColor(1f, 0.90f, 0.10f, 1f);
            startOutlineFont.setColor(0f, 0f, 0f, 1f);

            fondoRosa       = game.assets.get(Assets.FONDO_ROSA, Texture.class);
            fondoAzul       = game.assets.get(Assets.FONDO_AZUL, Texture.class);
            fondoAzulOscuro = game.assets.get(Assets.FONDO_AZULOSCURO, Texture.class);

            plataformaRuinas  = game.assets.get(Assets.PLAT_RUINAS, Texture.class);
            plataformaMedia   = game.assets.get(Assets.PLAT_MEDIA, Texture.class);
            plataformaModerna = game.assets.get(Assets.PLAT_MODERNA, Texture.class);

            // OJO: Asegúrate de que esos nombres existan y estén cargados
            enemyAzul   = game.assets.get(Assets.BICHOAZUL, Texture.class);
            enemyVerde  = game.assets.get(Assets.BICHOVERDE, Texture.class);
            enemyLila   = game.assets.get(Assets.BICHOLILA, Texture.class);

            // tu plataforma rota (asegúrate de tenerlo cargado en Assets.load())
            plataformaRotaTex = game.assets.get(Assets.PLAT_ROTA, Texture.class);

            ruinasTex = game.assets.get(Assets.RUINAS, Texture.class);

            pIdle = game.assets.get(Assets.PLAYER_IDLE, Texture.class);
            pIzq  = game.assets.get(Assets.PLAYER_IZQ, Texture.class);
            pDer  = game.assets.get(Assets.PLAYER_DER, Texture.class);
            pActual = pIdle;

            btnPauseTex = game.assets.get(Assets.BTN_PAUSE, Texture.class);

            // ===== Cargar sonido de aterrizaje =====
            if (Gdx.files.internal(LAND_MUSIC_PATH).exists()) {
                landMusic = Gdx.audio.newMusic(Gdx.files.internal(LAND_MUSIC_PATH));
                landMusic.setLooping(false);
                landMusic.setVolume(1f);
            } else {
                Gdx.app.error("AUDIO", "NO EXISTE: " + LAND_MUSIC_PATH);
            }

            scoreTex = game.assets.get(Assets.SCORE_IMG, Texture.class);

            // ✅ SOLO la primera vez que entras al juego
            setNivelVisual(0);
            resetWorld();

            initialized = true;
        }

        updateUiPositions();

        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {

                Vector3 v = new Vector3(screenX, screenY, 0);
                viewport.unproject(v);

                float worldW = viewport.getWorldWidth();
                float worldH = viewport.getWorldHeight();

                float visibleLeft   = cam.position.x - worldW / 2f;
                float visibleBottom = cam.position.y - worldH / 2f;

                float hudX = v.x - visibleLeft;
                float hudY = v.y - visibleBottom;

                if (btnPause != null && btnPause.contains(hudX, hudY)) {
                    game.setScreen(new PauseScreen(game, GameScreen.this));
                    return true;
                }

                if (!started) {
                    started = true;
                    velY = JUMP_VEL;
                }

                return true;
            }
        });
    }

    private void updateUiPositions() {
        float worldW = viewport.getWorldWidth();
        float worldH = viewport.getWorldHeight();

        float pauseSize = 150f;
        float margin = 12f;

        btnPause = new Rectangle(
            worldW - pauseSize - margin,
            worldH - pauseSize - margin,
            pauseSize,
            pauseSize
        );
    }

    private void setNivelVisual(int nivel) {
        if (nivel == nivelVisual) return;
        nivelVisual = nivel;

        if (nivelVisual == 0) {
            fondo = fondoRosa;
            plataformaTex = plataformaRuinas;
        } else if (nivelVisual == 1) {
            fondo = fondoAzul;
            plataformaTex = plataformaMedia;
        } else {
            fondo = fondoAzulOscuro;
            plataformaTex = plataformaModerna;
        }
    }

    private Platform makePlatform(float x, float y, boolean allowMoving) {
        boolean moving = allowMoving && MathUtils.randomBoolean(MOVING_CHANCE);
        float speed = moving ? MathUtils.random(MOVING_SPEED_MIN, MOVING_SPEED_MAX) : 0f;

        boolean breakable = MathUtils.randomBoolean(BREAKABLE_CHANCE);

        return new Platform(new Rectangle(x, y, PLATFORM_W, PLATFORM_H), moving, speed, breakable);
    }

    private void maybeSpawnEnemyOn(Platform p) {
        if (!MathUtils.randomBoolean(ENEMY_SPAWN_CHANCE)) return;

        Enemy.Type type = Enemy.Type.values()[MathUtils.random(2)];
        Texture tex = (type == Enemy.Type.AZUL) ? enemyAzul
            : (type == Enemy.Type.VERDE) ? enemyVerde
            : enemyLila;

        float x = p.rect.x + (p.rect.width - ENEMY_W) / 2f;
        float y = p.rect.y + p.rect.height;

        enemies.add(new Enemy(tex, x, y, type));
    }

    private void resetWorld() {
        started = false;
        velY = 0f;
        knockbackX = 0f;

        ruinasDesactivadas = false;

        nivelVisual = -1;
        setNivelVisual(0);

        plataformas.clear();
        enemies.clear();

        float worldH = viewport.getWorldHeight();
        float bottomVisible = (VH / 2f) - worldH / 2f;
        float groundY = bottomVisible;

        ruinasBaseY = groundY;
        ruinasAlpha = 1f;
        ruinasFading = false;

        float firstPlatformX = (VW - PLATFORM_W) / 2f;
        float firstPlatformY = groundY + 90f;

        Platform first = new Platform(
            new Rectangle(firstPlatformX, firstPlatformY, PLATFORM_W, PLATFORM_H),
            false,
            0f,
            false
        );
        first.dir = 1;
        plataformas.add(first);

        player = new Rectangle(
            (VW - PLAYER_W) / 2f,
            firstPlatformY + PLATFORM_H + 6f,
            PLAYER_W,
            PLAYER_H
        );

        maxY = player.y;
        score = 0;

        float y = firstPlatformY;

        for (int i = 0; i < 10; i++) {
            y += STEP_Y;
            float x = MathUtils.random(0f, VW - PLATFORM_W);
            Platform p = makePlatform(x, y, true);
            plataformas.add(p);
            maybeSpawnEnemyOn(p);
        }
        nextY = y;

        cam.position.set(VW / 2f, VH / 2f, 0);
        cam.update();
    }

    private float deadZone(float v, float dz) {
        return (Math.abs(v) < dz) ? 0f : v;
    }

    private void handlePlatformCollision(float oldY) {
        if (velY >= 0) return;

        float feetW = player.width * 0.35f;
        float feetX = player.x + (player.width - feetW) / 2f;

        float oldFeetY = oldY;
        float newFeetY = player.y;

        final float EPS = 25f;

        for (Platform p : plataformas) {
            if (p.broken) continue;

            Rectangle r = p.rect;
            float platTop = r.y + r.height;

            boolean crossedTop = oldFeetY >= platTop && newFeetY <= platTop;
            if (!crossedTop) continue;

            boolean feetOverX = feetX < r.x + r.width && feetX + feetW > r.x;
            if (!feetOverX) continue;

            if (Math.abs(newFeetY - platTop) <= EPS) {
                player.y = platTop;
                velY = JUMP_VEL;

                playLand(); // 🔊 sonido al tocar plataforma

                if (p.breakable) {
                    p.broken = true;
                    p.brokenTime = 0f;
                }
                break;
            }
        }
    }

    private void spawnPlatformAbove() {
        nextY += STEP_Y;
        float x = MathUtils.random(0f, VW - PLATFORM_W);

        Platform p = makePlatform(x, nextY, true);
        plataformas.add(p);

        // NUEVO: quizá aparece un bicho encima
        maybeSpawnEnemyOn(p);
    }

    private void updateMovingPlatforms(float dt) {
        for (Platform p : plataformas) {
            if (!p.moving) continue;
            if (p.broken) continue;

            p.rect.x += p.speed * p.dir * dt;

            if (p.rect.x <= 0f) {
                p.rect.x = 0f;
                p.dir = 1;
            } else if (p.rect.x + p.rect.width >= VW) {
                p.rect.x = VW - p.rect.width;
                p.dir = -1;
            }
        }
    }

    private void updateBreakables(float dt) {
        for (int i = plataformas.size - 1; i >= 0; i--) {
            Platform p = plataformas.get(i);
            if (!p.broken) continue;

            p.brokenTime += dt;
            if (p.brokenTime >= BROKEN_LIFETIME) {
                plataformas.removeIndex(i);
            }
        }
    }

    private void updateEnemiesFollowPlatforms() {
        // Mantener bichos “pegados” a plataformas (por si la plataforma se mueve)
        // y limpiar si se quedan sin plataforma visible
        for (int i = enemies.size - 1; i >= 0; i--) {
            Enemy e = enemies.get(i);

            // si el bicho está muy por debajo, lo quitamos
            if (e.bounds.y < cam.position.y - viewport.getWorldHeight()) {
                enemies.removeIndex(i);
            }
        }
    }

    private void checkEnemyCollision() {
        for (int i = enemies.size - 1; i >= 0; i--) {
            Enemy e = enemies.get(i);
            if (player.overlaps(e.bounds)) {
                pushPlayer(e.type);
                enemies.removeIndex(i); // desaparece al tocar
            }
        }
    }

    private void update(float dt) {
        float tiltRaw = -Gdx.input.getAccelerometerX();
        tiltFiltered = tiltFiltered + (tiltRaw - tiltFiltered) * SMOOTH;

        float tilt = deadZone(tiltFiltered, DEAD_ZONE);
        float vx = MathUtils.clamp(tilt * MOVE_SPEED, -MOVE_SPEED, MOVE_SPEED);

        // aplicar knockback (empujón)
        knockbackX = MathUtils.lerp(knockbackX, 0f, 1f - (float)Math.exp(-KNOCKBACK_DAMP * dt));

        player.x += (vx + knockbackX) * dt;

        if (vx > 40) pActual = pDer;
        else if (vx < -40) pActual = pIzq;
        else pActual = pIdle;

        if (player.x + player.width < 0) player.x = VW;
        if (player.x > VW) player.x = -player.width;

        updateMovingPlatforms(dt);

        if (started) {
            float oldY = player.y;

            velY -= GRAVITY * dt;
            player.y += velY * dt;

            handlePlatformCollision(oldY);

            if (player.y > maxY) {
                maxY = player.y;
                score = (int) (maxY / 100f);
            }

            if (score >= 400) setNivelVisual(2);
            else if (score >= 200) setNivelVisual(1);
            else setNivelVisual(0);
        }

        // Enemigos: colisión y limpieza
        checkEnemyCollision();
        updateEnemiesFollowPlatforms();

        // plataformas rotas -> desaparecen tras un momento
        updateBreakables(dt);

        cam.position.x = VW / 2f;
        cam.position.y = Math.max(VH / 2f, player.y + 500f);
        cam.update();

        float worldH = viewport.getWorldHeight();
        float bottomVisible = cam.position.y - worldH / 2f;

        if (!ruinasDesactivadas && !ruinasFading) {
            if (bottomVisible > ruinasBaseY + RUINAS_H * 0.65f) {
                ruinasFading = true;
            }
        }

        if (!ruinasDesactivadas && ruinasFading) {
            ruinasAlpha -= RUINAS_FADE_SPEED * dt;
            if (ruinasAlpha <= 0f) {
                ruinasAlpha = 0f;
                ruinasDesactivadas = true;
            }
        }

        float topVisible = cam.position.y + worldH / 2f + 300f;
        while (nextY < topVisible) spawnPlatformAbove();

        float killY = cam.position.y - worldH / 2f - 600f;

        for (int i = plataformas.size - 1; i >= 0; i--) {
            Platform p = plataformas.get(i);
            if (p.rect.y + p.rect.height < killY) {
                plataformas.removeIndex(i);
            }
        }

        // limpiar bichos que quedaron por debajo
        for (int i = enemies.size - 1; i >= 0; i--) {
            if (enemies.get(i).bounds.y + enemies.get(i).bounds.height < killY) {
                enemies.removeIndex(i);
            }
        }

        if (started && player.y < killY - 300f) {
            game.setScreen(new GameOverScreen(game, score));
        }
    }

    private void drawOutlinedText(BitmapFont outline, BitmapFont fill, String text, float x, float y, float outlinePx) {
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
        float dt = Math.min(delta, 1f / 30f);
        update(dt);

        ScreenUtils.clear(0, 0, 0, 1);

        viewport.apply();
        batch.setProjectionMatrix(cam.combined);

        float worldW = viewport.getWorldWidth();
        float worldH = viewport.getWorldHeight();

        batch.begin();

        // Fondo
        batch.draw(
            fondo,
            cam.position.x - worldW / 2f,
            cam.position.y - worldH / 2f,
            worldW,
            worldH
        );

        // Ruinas (con fade)
        if (!ruinasDesactivadas && ruinasTex != null) {
            float bottomVisible = cam.position.y - worldH / 2f;
            float groundY = bottomVisible;

            float deltaUp = Math.max(0f, bottomVisible - ruinasBaseY);
            float parallaxOffset = -deltaUp * (1f - RUINAS_PARALLAX);
            float ruinasY = groundY + parallaxOffset;

            float oldA = batch.getColor().a;
            batch.setColor(1f, 1f, 1f, oldA * ruinasAlpha);

            batch.draw(
                ruinasTex,
                cam.position.x - worldW / 2f,
                ruinasY,
                worldW,
                RUINAS_H
            );

            batch.setColor(1f, 1f, 1f, oldA);
        }

        // Plataformas
        for (Platform p : plataformas) {
            Rectangle r = p.rect;

            Texture tex = plataformaTex;
            if (p.broken && plataformaRotaTex != null) {
                tex = plataformaRotaTex;
            }

            batch.draw(tex, r.x, r.y, r.width, r.height);
        }

        // Enemigos (encima de plataformas)
        for (Enemy e : enemies) {
            batch.draw(e.texture, e.bounds.x, e.bounds.y, e.bounds.width, e.bounds.height);
        }

        // Player
        batch.draw(pActual, player.x, player.y, player.width, player.height);

        // Botón pause (HUD)
        if (btnPauseTex != null && btnPause != null) {
            batch.draw(
                btnPauseTex,
                cam.position.x - worldW / 2f + btnPause.x,
                cam.position.y - worldH / 2f + btnPause.y,
                btnPause.width,
                btnPause.height
            );
        }

        // Score HUD
        float uiLeft = cam.position.x - worldW / 2f;
        float uiBottom = cam.position.y - worldH / 2f;

        float margin = 16f;
        float imgW = 350f;
        float imgH = 140f;

        float imgX = uiLeft + margin;
        float imgY = uiBottom + worldH - margin - imgH;

        if (scoreTex != null) {
            batch.draw(scoreTex, imgX, imgY, imgW, imgH);

            font.getData().setScale(2.0f);
            String scoreText = "Altura " + score + " m";
            layout.setText(font, scoreText);

            float textX = imgX + (imgW - layout.width) / 2f;
            float textY = imgY + (imgH + layout.height) / 2f + 4f;

            font.draw(batch, layout, textX, textY);
        }

        // “Pulsa para comenzar”
        if (!started) {
            startAnimTime += delta;

            float alpha = 0.65f + 0.35f * MathUtils.sin(startAnimTime * 4f);
            float scale = 2.8f + 0.12f * MathUtils.sin(startAnimTime * 4f);

            String t = "PULSA PARA \n COMENZAR";

            startOutlineFont.getData().setScale(scale);
            startFillFont.getData().setScale(scale);

            startOutlineFont.setColor(0f, 0f, 0f, alpha);
            startFillFont.setColor(1f, 0.90f, 0.10f, alpha);

            layout.setText(startFillFont, t);

            float x = cam.position.x - layout.width / 2f;
            float y = cam.position.y - 170f;

            drawOutlinedText(startOutlineFont, startFillFont, t, x, y, 3.5f);

            startOutlineFont.setColor(Color.BLACK);
            startFillFont.setColor(Color.WHITE);
        }

        font.getData().setScale(1f);
        batch.end();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
        updateUiPositions();
    }

    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        if (batch != null) batch.dispose();
        if (font != null) font.dispose();
        if (startFillFont != null) startFillFont.dispose();
        if (startOutlineFont != null) startOutlineFont.dispose();
        if (landMusic != null) landMusic.dispose();
        // OJO: enemy/fondos/plataformas NO se disponen aquí porque vienen del AssetManager
    }

    @Override
    public boolean isGameStarted() {
        return started;
    }

    @Override
    public void saveGame() {
        com.badlogic.gdx.Preferences prefs = Gdx.app.getPreferences(PREFS_NAME);

        prefs.putBoolean(K_HAS_SAVE, true);
        prefs.putBoolean(K_STARTED, started);
        prefs.putInteger(K_SCORE, score);
        prefs.putFloat(K_MAXY, maxY);
        prefs.putFloat(K_VELY, velY);
        prefs.putInteger(K_NIVEL, nivelVisual);

        if (player != null) {
            prefs.putFloat(K_PLAYERX, player.x);
            prefs.putFloat(K_PLAYERY, player.y);
        }

        if (cam != null) {
            prefs.putFloat(K_CAMX, cam.position.x);
            prefs.putFloat(K_CAMY, cam.position.y);
        }

        prefs.putFloat(K_NEXTY, nextY);

        prefs.putFloat(K_RUINAS_BASEY, ruinasBaseY);
        prefs.putFloat(K_RUINAS_ALPHA, ruinasAlpha);
        prefs.putBoolean(K_RUINAS_FADING, ruinasFading);
        prefs.putBoolean(K_RUINAS_OFF, ruinasDesactivadas);

        prefs.putInteger(K_PLAT_COUNT, plataformas.size);
        for (int i = 0; i < plataformas.size; i++) {
            Platform p = plataformas.get(i);
            prefs.putFloat(K_PLAT_X + i, p.rect.x);
            prefs.putFloat(K_PLAT_Y + i, p.rect.y);
            prefs.putBoolean(K_PLAT_MOV + i, p.moving);
            prefs.putFloat(K_PLAT_SPD + i, p.speed);
            prefs.putInteger(K_PLAT_DIR + i, p.dir);

            prefs.putBoolean(K_PLAT_BREAK + i, p.breakable);
            prefs.putBoolean(K_PLAT_BROKEN + i, p.broken);
            prefs.putFloat(K_PLAT_BROKENT + i, p.brokenTime);
        }

        prefs.flush();
    }

    @Override
    public void loadGame() {
        com.badlogic.gdx.Preferences prefs = Gdx.app.getPreferences(PREFS_NAME);

        if (!prefs.getBoolean(K_HAS_SAVE, false)) {
            resetWorld();
            return;
        }

        started = prefs.getBoolean(K_STARTED, false);
        score = prefs.getInteger(K_SCORE, 0);
        maxY = prefs.getFloat(K_MAXY, 0f);
        velY = prefs.getFloat(K_VELY, 0f);
        int savedNivel = prefs.getInteger(K_NIVEL, 0);

        float px = prefs.getFloat(K_PLAYERX, (VW - PLAYER_W) / 2f);
        float py = prefs.getFloat(K_PLAYERY, 200f);

        if (player == null) player = new Rectangle(px, py, PLAYER_W, PLAYER_H);
        player.x = px;
        player.y = py;

        nextY = prefs.getFloat(K_NEXTY, py);

        ruinasBaseY = prefs.getFloat(K_RUINAS_BASEY, 0f);
        ruinasAlpha = prefs.getFloat(K_RUINAS_ALPHA, 1f);
        ruinasFading = prefs.getBoolean(K_RUINAS_FADING, false);
        ruinasDesactivadas = prefs.getBoolean(K_RUINAS_OFF, false);

        plataformas.clear();
        enemies.clear(); // los bichos se regeneran según plataformas
        int count = prefs.getInteger(K_PLAT_COUNT, 0);

        for (int i = 0; i < count; i++) {
            float x = prefs.getFloat(K_PLAT_X + i, 0f);
            float y = prefs.getFloat(K_PLAT_Y + i, 0f);
            boolean mov = prefs.getBoolean(K_PLAT_MOV + i, false);
            float spd = prefs.getFloat(K_PLAT_SPD + i, 0f);
            int dir = prefs.getInteger(K_PLAT_DIR + i, 1);

            boolean brk = prefs.getBoolean(K_PLAT_BREAK + i, false);

            Platform plat = new Platform(new Rectangle(x, y, PLATFORM_W, PLATFORM_H), mov, spd, brk);
            plat.dir = (dir == 0) ? 1 : dir;

            plat.broken = prefs.getBoolean(K_PLAT_BROKEN + i, false);
            plat.brokenTime = prefs.getFloat(K_PLAT_BROKENT + i, 0f);

            plataformas.add(plat);

            // regenerar bichos al cargar (si quieres 1:1 exacto habría que guardarlos)
            if (!plat.broken) maybeSpawnEnemyOn(plat);
        }

        nivelVisual = -1;
        setNivelVisual(savedNivel);

        float cx = prefs.getFloat(K_CAMX, VW / 2f);
        float cy = prefs.getFloat(K_CAMY, Math.max(VH / 2f, player.y + 500f));
        cam.position.set(cx, cy, 0);
        cam.update();
    }

    public static void clearSavedGame() {
        com.badlogic.gdx.Preferences prefs = Gdx.app.getPreferences("savegame");
        prefs.clear();
        prefs.flush();
    }
}
