package com.telepathicgrunt.the_bumblezone.client.rendering.stickygrabby;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.phys.Vec3;

public class StickyGrabbyRenderState extends EntityRenderState {
    public Vec3 offset = Vec3.ZERO;
    public Vec3 start = Vec3.ZERO;
    public Vec3 end = Vec3.ZERO;
    public int startBlockLight = 0;
    public int endBlockLight = 0;
    public int startSkyLight = 15;
    public int endSkyLight = 15;
    public boolean slack = true;
}
