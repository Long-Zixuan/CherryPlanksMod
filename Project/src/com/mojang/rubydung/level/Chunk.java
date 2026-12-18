package com.mojang.rubydung.level;

import com.mojang.rubydung.Textures;
import com.mojang.rubydung.phys.AABB;
import org.lwjgl.opengl.GL11;

public class Chunk {
    public AABB aabb;
    public final Level level;
    public final int x0;
    public final int y0;
    public final int z0;
    public final int x1;
    public final int y1;
    public final int z1;
    private boolean dirty = true;
    private int lists = -1;
    private static int texture = Textures.loadTexture("/terrain.png", 9728);
    private static Tesselator t = new Tesselator();
    public static int rebuiltThisFrame = 0;
    public static int updates = 0;

    public Chunk(Level level, int x0, int y0, int z0, int x1, int y1, int z1) {
        super();
        this.level = level;
        this.x0 = x0;
        this.y0 = y0;
        this.z0 = z0;
        this.x1 = x1;
        this.y1 = y1;
        this.z1 = z1;
        this.aabb = new AABB(x0, y0, z0, x1, y1, z1);
        this.lists = GL11.glGenLists(2);
    }

    private void rebuild(int layer) {
        if (rebuiltThisFrame == 2) {
            return;
        }
        this.dirty = false;
        updates++;
        rebuiltThisFrame++;
        GL11.glNewList(this.lists + layer, GL11.GL_COMPILE);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture);
        t.init();
        int tiles = 0;
        for (int x = x0; x < x1; x++) {
            for (int y = y0; y < y1; y++) {
                for (int z = z0; z < z1; z++) {
                    if (level.isTile(x, y, z)) 
                    {
                        int tex = y != level.depth * 2 / 3 ? 1 : 0;
                        tex = y > level.depth * 2 / 3 ? 2 : tex; //显示樱花木板
                        tiles++;
                        switch(tex)
                        {
                            case 0://我赌100块，notch这里把石头和草写反了
                                Tile.rock.render(t, level, layer, x, y, z);
                                break;
                            case 1:
                                Tile.grass.render(t, level, layer, x, y, z);
                                break;
                            case 2:
                                Tile.cherryPlanks.render(t, level, layer, x, y, z);
                                break;
                            default:
                                //ERROR
                                System.err.println("[LoongLy Cherry Plank Mod]Error:Undefine Tex id");
                                break;
                        }
                    }
                }
            }
        }
        t.flush();
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glEndList();
    }

    public void render(int layer) {
        if (this.dirty) {
            this.rebuild(0);
            this.rebuild(1);
        }
        GL11.glCallList(this.lists + layer);
    }

    public void setDirty() {
        this.dirty = true;
    }
}
