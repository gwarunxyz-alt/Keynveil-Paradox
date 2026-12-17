package kp.game.entity.enemy;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Rectangle;

import java.util.ArrayList;
import java.util.List;

import kp.game.entity.Player;
import kp.game.ui.EnemyHealthBar;

public class EnemyManager {

    // =====================================================
    // ALL ENEMIES
    // =====================================================

    private final List<Enemy> enemies =
        new ArrayList<>();

    private final EnemyHealthBar enemyHealthBar =
        new EnemyHealthBar();
    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public EnemyManager() {

        // Change this position to your desired spawn point.

        enemies.add(
            new Slime1(
                830f,
                500f
            )
        );
    }


    // =====================================================
    // ADD ENEMY
    //
    // Later:
    //
    // enemyManager.addEnemy(
    //     new Slime1(x, y)
    // );
    //
    // enemyManager.addEnemy(
    //     new Goblin(x, y)
    // );
    // =====================================================

    public void addEnemy(
        Enemy enemy
    ) {

        if (enemy == null) {

            return;
        }


        enemies.add(
            enemy
        );
    }


    // =====================================================
    // UPDATE ALL ENEMIES
    // =====================================================

    public void update(float delta, Player player) {

        for (Enemy enemy : enemies) {
            enemy.update(delta, player);
        }

        enemies.removeIf(enemy ->
            enemy instanceof Slime1
                && ((Slime1) enemy).shouldRemove());
    }


    // =====================================================
    // CHECK PLAYER COLLISION
    //
    // Works with EVERY enemy implementing Enemy.
    // =====================================================

    public boolean collidesWithEnemy(
        Rectangle playerBounds
    ) {

        if (playerBounds == null) {

            return false;
        }


        for (
            Enemy enemy :
            enemies
        ) {

            Rectangle enemyBounds =
                enemy.getBounds();


            if (
                enemyBounds != null
                    &&
                    playerBounds.overlaps(
                        enemyBounds
                    )
            ) {

                return true;
            }
        }


        return false;
    }

    public void updateCombat(Player player) {

        // =========================================
        // PLAYER ATTACKS ENEMIES
        // =========================================

        if (player.canDealAttackDamage()) {

            Rectangle attackBounds =
                player.getAttackBounds();

            for (Enemy enemy : enemies) {

                if (
                    attackBounds.overlaps(
                        enemy.getBounds()
                    )
                ) {

                    enemy.getStats().takeDamage(player.getAttackDamage());

                    enemy.triggerHitEffect();

                    if (enemy.getStats().getHealth() <= 0 && enemy instanceof Slime1) {
                        ((Slime1) enemy).die();
                    }

// Prevent hitting twice
                    player.markAttackDamageTriggered();

                    System.out.println(
                        "Enemy hit! HP: "
                            + enemy.getStats().getHealth()
                    );

                    // One enemy per swing for now
                    break;
                }
            }
        }


        // =========================================
// ENEMIES ATTACK PLAYER
// =========================================

        for (Enemy enemy : enemies) {

            if (enemy instanceof Slime1) {

                Slime1 slime = (Slime1) enemy;

                // Slime must reach its damage frame
                // AND its attack hitbox must touch Orion
                if (
                    slime.shouldDealDamage()
                        &&
                        slime.getAttackBounds().overlaps(
                            player.getBounds()
                        )
                ) {

                    // Damage Orion
                    player.getStats().takeDamage(
                        slime.getStats().getAttackDamage()
                    );

                    // Orion hit effect
                    player.triggerHitEffect();

                    System.out.println(
                        "SLIME HIT ORION! HP: "
                            + player.getStats().getHealth()
                    );
                }
            }
        }
    }

    // =====================================================
    // RENDER ALL ENEMIES
    // =====================================================

    public void render(SpriteBatch batch) {
        for (Enemy enemy : enemies) {
            enemy.render(batch);
        }
    }


    public List<Enemy> getEnemies() {

        return enemies;
    }

    public void renderHealthBars(Matrix4 projection) {

        for (Enemy enemy : enemies) {

            EnemyStats stats = enemy.getStats();
            Rectangle bounds = enemy.getBounds();

            // Small health bar like your reference image
            float barWidth = 14f;

            // Center horizontally over enemy
            float barX = bounds.x + (bounds.width / 2f) - (barWidth / 2f);

            // Above enemy
            float barY = bounds.y + bounds.height + 10f;
            enemyHealthBar.render(projection, barX, barY, barWidth, stats.getHealth(), stats.getMaxHealth());
        }
    }

    // =====================================================
    // DISPOSE
    // =====================================================

    public void dispose() {

        for (Enemy enemy : enemies) {
            enemy.dispose();
        }

        enemies.clear();

        enemyHealthBar.dispose();
    }
}
