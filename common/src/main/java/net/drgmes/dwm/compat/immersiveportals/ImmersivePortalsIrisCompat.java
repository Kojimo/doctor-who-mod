package net.drgmes.dwm.compat.immersiveportals;

import net.drgmes.dwm.setup.ModCompats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import qouteall.imm_ptl.core.render.context_management.PortalRendering;

/**
 * Iris breaks Immersive Portals clipping, so the exterior TARDIS mesh can show through the
 * portal. Hide the mesh of the TARDIS the portal comes out of, other ones stay visible.
 */
public final class ImmersivePortalsIrisCompat {
    private ImmersivePortalsIrisCompat() {
    }

    public static boolean shouldHideExteriorShellForPortalView(BlockPos exteriorPos) {
        if (!ModCompats.immersivePortals() || !ModCompats.iris()) return false;
        if (!PortalRendering.isRendering()) return false;

        // The portal comes out on the front face of its own exterior, less than a block from its center
        Vec3d destination = PortalRendering.getRenderingPortal().getDestPos();
        return Vec3d.ofCenter(exteriorPos).squaredDistanceTo(destination) < 1;
    }
}
