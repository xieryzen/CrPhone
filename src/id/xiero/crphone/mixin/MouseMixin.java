package id.xiero.crphone.mixin;
import id.xiero.crphone.Phone;
import net.minecraft.client.Mouse;
import net.minecraft.client.input.MouseInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(Mouse.class)
abstract class MouseMixin {
 @Inject(method="onMouseButton",at=@At("HEAD"),cancellable=true)
 private void crphoneButton(long window,MouseInput input,int action,CallbackInfo ci){if(Phone.click(input.button(),action))ci.cancel();}
 @Inject(method="onMouseScroll",at=@At("HEAD"),cancellable=true)
 private void crphoneScroll(long window,double horizontal,double vertical,CallbackInfo ci){if(Phone.wheel(vertical))ci.cancel();}
}
