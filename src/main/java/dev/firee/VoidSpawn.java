package dev.firee;

import javax.annotation.Nonnull;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;

public class VoidSpawn extends JavaPlugin {
    private static VoidSpawn instance;
    public Manager manager;

    public static VoidSpawn get() {
        return instance;
    }

    public VoidSpawn(@Nonnull JavaPluginInit init) {
        super(init);
        instance = this;
    }
    @Override
    protected void setup() {
        super.setup();
    }

    @Override
    protected void start() {
        manager = new Manager(this);
        this.getEntityStoreRegistry().registerSystem(new VoidEvent());
    }

    @Override
    protected void shutdown() {
        getLogger().atInfo().log("Plugin shutting down!");
        if (manager != null) {
            if (manager.save("config.json")) {
                getLogger().atInfo().log("Saved config.json");
            } else {
                getLogger().atWarning().log("Couldn't save config.json");
            }
            getTaskRegistry().shutdown();
        }
        this.getEntityStoreRegistry().shutdown();
        instance = null;
    }

}
