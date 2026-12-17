package kp.game.combat;

import kp.game.entity.Player;

public class PlayerDamageSystem {

    private static final float DAMAGE_COOLDOWN = 1.0f;

    private float damageTimer = 0f;

    public void update(float delta) {

        if (damageTimer > 0f) {
            damageTimer -= delta;
        }
    }

    // =====================================================
    // DAMAGE PLAYER
    // =====================================================

    public void damagePlayer(
        Player player,
        float damage
    ) {

        // Player is temporarily invincible
        if (damageTimer > 0f) {
            return;
        }

        player.getStats().takeDamage(damage);

        // Start invincibility timer
        damageTimer = DAMAGE_COOLDOWN;

        System.out.println(
            "Player took " + damage + " damage!"
        );

        System.out.println(
            "Health: "
                + player.getStats().getHealth()
                + " / "
                + player.getStats().getMaxHealth()
        );


        // Check death
        if (player.getStats().isDead()) {

            onPlayerDeath(player);
        }
    }


    // =====================================================
    // CAN PLAYER TAKE DAMAGE?
    // =====================================================

    public boolean canTakeDamage() {

        return damageTimer <= 0f;
    }


    // =====================================================
    // PLAYER DEATH
    // =====================================================

    private void onPlayerDeath(Player player) {

        System.out.println(
            "PLAYER DIED"
        );

        // Later:
        // death animation
        // disable movement
        // fade screen
        // respawn
        // game over screen
    }
}
