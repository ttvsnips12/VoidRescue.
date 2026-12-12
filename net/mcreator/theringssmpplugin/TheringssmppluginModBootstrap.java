package net.mcreator.theringssmpplugin;

import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.bootstrap.PluginBootstrap;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventManager;

public class TheringssmppluginModBootstrap implements PluginBootstrap {
   public void bootstrap(BootstrapContext context) {
      LifecycleEventManager<BootstrapContext> lifecycle = context.getLifecycleManager();
   }
}
