package net.drgmes.dwm.compat.immersiveportals;

import net.drgmes.dwm.setup.ModCompats;
import qouteall.imm_ptl.core.render.context_management.PortalRendering;

/**
 * Iris breaks Immersive Portals clipping, so the exterior TARDIS mesh can show through the
 * portal. Hide that mesh while IP is rendering through a portal, with or without a shader pack.
 */
public final class ImmersivePortalsIrisCompat {
    private ImmersivePortalsIrisCompat() {
    }

    public static boolean shouldHideExteriorShellForPortalView() {
        if (!ModCompats.immersivePortals() || !ModCompats.iris()) return false;
        return PortalRendering.isRendering();
    }
}
