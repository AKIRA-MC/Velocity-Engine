package fr.rhodless.velocity.command.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;




@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Command {
    /**
     * Permet de définir le nom de la commande.
     * Le premier élément étant la commande principale et les autres étant les alias
     *
     * @return les différents noms de la commande
     */
    String[] names();

    int weight() default 0;

    /**
     * Définir la commande asynchrone permet d'exécuter la commande dans un thread séparé.
     * Si la commande est asynchrone, le thread principal ne sera pas bloqué pendant l'exécution de la commande.
     *
     * @return si la commande est asynchrone
     */
    boolean async() default false;

    /**
     * Définir la description de la commande permet d'afficher la description de la commande dans la commande d'aide.
     * Si la description est vide, la commande n'apparaitra pas dans la commande d'aide.
     *
     * @return la description de la commande
     */
    String description() default "";
}