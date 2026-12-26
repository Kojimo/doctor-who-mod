package net.drgmes.dwm.mixin;

import net.drgmes.dwm.common.tardis.TardisStateManager;
import net.drgmes.dwm.compat.immersiveportals.IMixinPortal;
import net.drgmes.dwm.utils.helpers.DimensionHelper;
import net.drgmes.dwm.utils.helpers.TardisHelper;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import qouteall.imm_ptl.core.portal.Portal;

import java.util.Objects;

// Immersive Portals is not remapped, so every loader name of the target methods is listed.
// Minecraft methods are called through Entity, otherwise NeoForge keeps their Yarn names.
@Mixin(Portal.class)
public class MixinPortal implements IMixinPortal {
    public String tardisId;
    public boolean isTardisEntrance;
    public boolean isTardisRoomsEntrance;

    @Override
    public String getTardisId() {
        return this.tardisId;
    }

    @Override
    public void setTardisId(String tardisId) {
        this.tardisId = tardisId;
    }

    @Override
    public IMixinPortal markAsTardisEntrance() {
        this.isTardisEntrance = true;
        return this;
    }

    @Override
    public IMixinPortal markAsTardisRoomsEntrance() {
        this.isTardisRoomsEntrance = true;
        return this;
    }

    @Inject(method = {"tick", "method_5773"}, at = @At("HEAD"), remap = false)
    public void tick(CallbackInfo ci) {
        Portal $this = (Portal) (Object) this;
        Entity entity = $this;
        if (entity.getWorld().isClient || entity.isRemoved()) return;

        boolean isTardisIdEmpty = this.tardisId == null || Objects.equals(this.tardisId, "");

        if (this.isTardisEntrance || this.isTardisRoomsEntrance) {
            if (isTardisIdEmpty) {
                entity.discard();
                return;
            }

            ServerWorld tardisWorld = DimensionHelper.getModWorld(this.tardisId, entity.getServer());
            if (!TardisHelper.isTardisDimension(tardisWorld)) {
                entity.discard();
                return;
            }

            if (this.isTardisEntrance) {
                TardisStateManager.get(tardisWorld).ifPresent((tardis) -> {
                    if (!tardis.getPortalsState().checkIsEntrancePortalEquals($this)) entity.discard();
                });
            }

            if (this.isTardisRoomsEntrance) {
                TardisStateManager.get(tardisWorld).ifPresent((tardis) -> {
                    if (!tardis.getPortalsState().checkIsRoomEntrancePortalEquals($this)) entity.discard();
                });
            }
        }
        else if (!isTardisIdEmpty) {
            entity.discard();
        }
    }

    @Inject(method = {"readCustomDataFromNbt", "readAdditionalSaveData", "method_5749"}, at = @At("HEAD"), remap = false)
    public void readCustomDataFromNbt(NbtCompound tag, CallbackInfo ci) {
        if (tag.contains("tardisId")) this.tardisId = tag.getString("tardisId");
        this.isTardisEntrance = tag.getBoolean("isTardisEntrance");
        this.isTardisRoomsEntrance = tag.getBoolean("isTardisRoomsEntrance");
    }

    @Inject(method = {"writeCustomDataToNbt", "addAdditionalSaveData", "method_5652"}, at = @At("HEAD"), remap = false)
    public void writeCustomDataToNbt(NbtCompound tag, CallbackInfo ci) {
        if (this.tardisId != null) tag.putString("tardisId", this.tardisId);
        tag.putBoolean("isTardisEntrance", this.isTardisEntrance);
        tag.putBoolean("isTardisRoomsEntrance", this.isTardisRoomsEntrance);
    }
}
