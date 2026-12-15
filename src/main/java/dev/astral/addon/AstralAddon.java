package dev.astral.addon;

import dev.astral.addon.modules.AutoAccept;
import com.mojang.logging.LogUtils;
import meteordevelopment.meteorclient.addons.GithubRepo;
import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.systems.modules.Category;
import meteordevelopment.meteorclient.systems.modules.Modules;
import org.slf4j.Logger;

public class AstralAddon extends MeteorAddon {
    public static final Logger LOG = LogUtils.getLogger();
    public static final Category CATEGORY = new Category("Astral");

    @Override
    public void onInitialize() {
        LOG.info("Initializing Astral Addon");

        // Modules
        Modules.get().add(new AutoAccept());
    }

    @Override
    public void onRegisterCategories() {
        Modules.registerCategory(CATEGORY);
    }

    @Override
    public String getPackage() {
        return "dev.astral.addon";
    }

    @Override
    public GithubRepo getRepo() {
        return new GithubRepo("astral6b6t", "astral-addon");
    }
}
