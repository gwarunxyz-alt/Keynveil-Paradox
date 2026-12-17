package kp.game.manager;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Array;

import kp.game.entity.NPC;
import kp.game.entity.Player;
import kp.game.npc.HoodedMan;

public class NPCManager {

    private final Array<NPC> npcs;

    private final HoodedMan hoodedMan;


    public NPCManager() {

        npcs = new Array<>();

        // Create NPCs
        hoodedMan = new HoodedMan();

        // Add NPCs
        npcs.add(hoodedMan);
    }


    // =====================================================
    // UPDATE ALL NPCS
    // =====================================================

    public void update(float delta) {

        for (NPC npc : npcs) {

            if (npc.isVisible()) {
                npc.update(delta);
            }
        }
    }


    // =====================================================
    // RENDER ALL NPCS
    // =====================================================

    public void render(SpriteBatch batch) {

        for (NPC npc : npcs) {

            if (npc.isVisible()) {
                npc.render(batch);
            }
        }
    }


    // =====================================================
    // FIND NPC NEAR PLAYER
    // =====================================================

    public NPC getNearbyNPC(Player player) {

        for (NPC npc : npcs) {

            if (
                npc.isVisible()
                    &&
                    npc.isPlayerNearby(player)
            ) {

                return npc;
            }
        }

        return null;
    }


    // =====================================================
    // GET ALL NPCS
    //
    // Player needs this for NPC collision.
    // =====================================================

    public Array<NPC> getNPCs() {

        return npcs;
    }


    // =====================================================
    // GET HOODED MAN
    //
    // Needed for the special Hooded Man event.
    // =====================================================

    public HoodedMan getHoodedMan() {

        return hoodedMan;
    }


    // =====================================================
    // DISPOSE ALL NPCS
    // =====================================================

    public void dispose() {

        /*
         * Your current NPC base class does not appear
         * to define dispose(), so HoodedMan is disposed
         * directly.
         */

        if (hoodedMan != null) {
            hoodedMan.dispose();
        }
    }
}
