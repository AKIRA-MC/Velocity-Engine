package fr.akiramc.velocity.command.annotations;

import fr.akiramc.velocity.util.ChatColor;
import net.kyori.adventure.text.format.NamedTextColor;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface MainCommand {
    String displayName();

    /**
     * Permet de définir le nom de la commande.
     * Le premier élément étant la commande principale et les autres étant les alias
     *
     * @return les différents noms de la commande
     */
    String[] names();

    /**
     * Permet de définir l'argument pour la commande d'aide.
     * Par exemple, si l'argument est "help", la commande d'aide sera "/command help"
     *
     * @return l'argument pour la commande d'aide
     */
    String helpCommand();

    int weight() default 0;

    /**
     * Définir la description de la commande permet d'afficher la description de la commande dans la commande d'aide.
     * Si la description est vide, la commande n'apparaitra pas dans la commande d'aide.
     *
     * @return permet de définir la description de la commande
     */
    String description() default "";

    /**
     * Définir l'usage de la commande permet d'afficher l'usage de la commande dans la commande d'aide.
     * Si l'usage est "none", l'usage de la commande sera générée automatiquement.
     *
     * @return permet de définir l'usage de la command
     */
    String usage() default "none";

    ChatColor darkColor() default ChatColor.GOLD;

    ChatColor normalColor() default ChatColor.GOLD;

    ChatColor lightColor() default ChatColor.YELLOW;

    boolean keyDescription() default false;
}
