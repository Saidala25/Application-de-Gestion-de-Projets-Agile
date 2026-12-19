package com.agile.projectmanager.pattern.adapter;

import com.agile.projectmanager.model.UserStory;

/** PATTERN ADAPTER - interface cible attendue par notre application. */
public interface ConvertisseurUserStory<T> {
    UserStory convertir(T source);
}
