package com.agile.projectmanager.pattern.command;

/** PATTERN COMMAND : une action du backlog, encapsulee, que l'on peut executer puis annuler. */
public interface Commande {
    void executer();
    void annuler();
    String description();
}
