package com.example.tpwhitelist;

import com.mojang.logging.LogUtils;
import meteordevelopment.meteorclient.addons.GithubRepo;
import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.commands.Commands;
import meteordevelopment.meteorclient.systems.modules.Category;
import meteordevelopment.meteorclient.systems.modules.Modules;
import com.example.tpwhitelist.commands.TpWhitelistCommand;
import org.slf4j.Logger;

public class TpWhitelistAddon extends MeteorAddon {
    public static final Logger LOG = LogUtils.getLogger();
    public static final Category CATEGORY = new Category("TP Whitelist");

    @Override
    public void onInitialize() {
        LOG.info("Initializing TP Whitelist addon");
        Commands.add(new TpWhitelistCommand());
        Modules.get().add(new TpWhitelistModule());
    }

    @Override
    public void onRegisterCategories() {
        Modules.registerCategory(CATEGORY);
    }

    @Override
    public String getPackage() {
        return "com.example.tpwhitelist";
    }

    @Override
    public GithubRepo getRepo() {
        return null;
    }
}
