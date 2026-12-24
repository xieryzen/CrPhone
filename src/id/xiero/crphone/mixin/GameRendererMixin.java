package id.xiero.crphone.mixin;

import id.xiero.crphone.Phone;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
abstract class GameRendererMixin {
 @Inject(method="getFov",at=@At("RETURN"))
 private void crphoneObserveWorldFov(Camera camera,float tickProgress,boolean changingFov,CallbackInfoReturnable<Float> cir){
  if(changingFov)Phone.observeWorldFov(cir.getReturnValue());
 }
}
