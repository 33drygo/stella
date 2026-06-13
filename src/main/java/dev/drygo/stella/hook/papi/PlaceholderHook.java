package dev.drygo.stella.hook.papi;

import dev.drygo.stella.hook.Hook;
import dev.drygo.stella.utils.SoftDependency;

// Registers the %stella_...% expansion when PlaceholderAPI is present (soft dependency).
public class PlaceholderHook extends Hook {

    @Override
    public String id() {
        return "placeholderapi";
    }

    @Override
    public boolean canRegister() {
        return SoftDependency.PLACEHOLDERAPI.isPresent();
    }

    @Override
    public void enable() {
        new StellaExpansion().register();
    }
}
