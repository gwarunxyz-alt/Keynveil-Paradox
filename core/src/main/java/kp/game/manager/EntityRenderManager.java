package kp.game.manager;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import kp.game.entity.Player;
import kp.game.entity.NPC;
import kp.game.entity.enemy.Enemy;
import kp.game.entity.enemy.EnemyManager;

public class EntityRenderManager {

    private static class RenderEntry {

        private final float y;
        private final Runnable renderAction;

        public RenderEntry(
            float y,
            Runnable renderAction
        ) {
            this.y = y;
            this.renderAction = renderAction;
        }
    }


    public void render(
        SpriteBatch batch,
        Player player,
        NPCManager npcManager,
        EnemyManager enemyManager
    ) {

        List<RenderEntry> renderList =
            new ArrayList<>();


        // =========================================
        // PLAYER
        // =========================================

        renderList.add(
            new RenderEntry(
                player.getBounds().y,
                () -> player.render(batch)
            )
        );


        // =========================================
        // NPCS
        // =========================================

        for (NPC npc : npcManager.getNPCs()) {

            if (npc.isVisible()) {

                renderList.add(
                    new RenderEntry(
                        npc.getBounds().y,
                        () -> npc.render(batch)
                    )
                );
            }
        }


        // =========================================
        // ENEMIES
        // =========================================

        for (Enemy enemy : enemyManager.getEnemies()) {

            renderList.add(
                new RenderEntry(
                    enemy.getBounds().y,
                    () -> enemy.render(batch)
                )
            );
        }


        // =========================================
        // Y-SORT
        //
        // Higher Y = rendered first = behind
        // Lower Y  = rendered last  = in front
        // =========================================

        renderList.sort(
            Comparator.comparingDouble(
                (RenderEntry entry) -> entry.y
            ).reversed()
        );


        // =========================================
        // DRAW EVERYTHING
        // =========================================

        for (RenderEntry entry : renderList) {
            entry.renderAction.run();
        }
    }
}
