package dev.steelpact.tweaks.mixin;

import com.tacz.guns.entity.EntityKineticBullet;
import dev.steelpact.tweaks.tracer.TracerSettings;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.projectile.Projectile;
import org.joml.Vector2d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

/**
 * Evaluates SteelPact tracer settings on bullet fire (nationality defaults + Z-menu overrides),
 * syncs both isTracerAmmo and custom RGB cleanly inside the spawn packet (zero extra packets),
 * and feeds EntityBulletRenderer via getTracerColorOverride / getTracerSizeOverride.
 */
@Mixin(value = EntityKineticBullet.class, remap = false)
public abstract class EntityKineticBulletTracerMixin {

    @Shadow
    private boolean isTracerAmmo;

    @Shadow
    private ResourceLocation gunId;

    @Shadow
    private ResourceLocation ammoId;

    @Unique
    private int steelpact$tracerRgb = -1;

    @Inject(method = "shoot(DDFLorg/joml/Vector2d;)V", at = @At("HEAD"))
    private void steelpact$applyTracerOnShoot(double velocity, double inaccuracy, float scatter,
                                              Vector2d spread, CallbackInfo ci) {
        EntityKineticBullet self = (EntityKineticBullet) (Object) this;
        if (self.level().isClientSide()) {
            return;
        }
        TracerSettings.ShotDecision dec = TracerSettings.evaluateShot(
            ((Projectile) self).getOwner(), this.gunId, this.ammoId
        );
        this.isTracerAmmo = dec.isTracer();
        this.steelpact$tracerRgb = dec.rgb();
    }

    @Inject(method = "writeSpawnData(Lnet/minecraft/network/FriendlyByteBuf;)V", at = @At("TAIL"))
    private void steelpact$writeTracerData(FriendlyByteBuf buf, CallbackInfo ci) {
        buf.writeBoolean(this.isTracerAmmo);
        buf.writeInt(this.steelpact$tracerRgb);
    }

    @Inject(method = "readSpawnData(Lnet/minecraft/network/FriendlyByteBuf;)V", at = @At("TAIL"))
    private void steelpact$readTracerData(FriendlyByteBuf buf, CallbackInfo ci) {
        if (buf.readableBytes() >= 5) {
            this.isTracerAmmo = buf.readBoolean();
            this.steelpact$tracerRgb = buf.readInt();
        }
    }

    @Inject(method = "getTracerColorOverride()Ljava/util/Optional;", at = @At("HEAD"), cancellable = true)
    private void steelpact$overrideTracerColor(CallbackInfoReturnable<Optional<float[]>> cir) {
        if (this.isTracerAmmo && this.steelpact$tracerRgb >= 0) {
            cir.setReturnValue(Optional.of(TracerSettings.rgbToFloats(this.steelpact$tracerRgb)));
        }
    }

    @Inject(method = "getTracerSizeOverride()F", at = @At("HEAD"), cancellable = true)
    private void steelpact$overrideTracerSize(CallbackInfoReturnable<Float> cir) {
        if (this.isTracerAmmo && this.steelpact$tracerRgb >= 0) {
            // Exact native 12ga realistic tracer thickness (1.0F = 0.005F base streak)
            cir.setReturnValue(1.0F);
        }
    }
}
