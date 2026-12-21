package com.claudeclient.module;

import com.claudeclient.setting.BoolSetting;
import com.claudeclient.setting.ChoiceSetting;
import com.claudeclient.setting.NumberSetting;

/** Réglages généraux du client (page « Options » du menu). Pas un vrai module : jamais dans la grille. */
public class ClientOptions extends Module {
    public static final String[] THEME_NAMES = {"Orange Claude", "Bleu", "Vert", "Rose", "Violet", "Rouge", "Cyan"};
    public static final int[] THEME_COLORS = {0xFFD97757, 0xFF5B9BFF, 0xFF4CC38A, 0xFFF06CA8, 0xFFA77BFF, 0xFFEF5350, 0xFF3FC8E0};

    public final ChoiceSetting theme = addChoice("Couleur du thème", THEME_NAMES, 0);
    public final NumberSetting hudOpacity = addNumber("Opacité du fond des modules (%)", 56, 0, 100, 2);
    public final NumberSetting menuDim = addNumber("Assombrissement du menu (%)", 75, 0, 100, 5);
    public final BoolSetting hideInDebug = addBool("Cacher le HUD avec F3", true);
    public final BoolSetting menuButton = addBool("Bouton Claude Client dans les menus", true);
    public final BoolSetting titleBranding = addBool("Branding sur l'écran titre", true);
    public final BoolSetting titleHint = addBool("Astuce du raccourci sur l'écran titre", true);
    public final BoolSetting windowTitle = addBool("Titre de fenêtre « Claude Client »", true);

    // Doit rester en dernier : les tableaux ci-dessus doivent exister avant la création de l'instance.
    private static final ClientOptions INSTANCE = new ClientOptions();

    private ClientOptions() {
        super("Options Claude", "Réglages généraux du client", Category.UTILITY, true, false, 0, 0);
    }

    public static ClientOptions get() {
        return INSTANCE;
    }

    public int accentColor() {
        return THEME_COLORS[theme.getIndex()];
    }

    @Override
    public boolean isToggleable() {
        return false;
    }
}
