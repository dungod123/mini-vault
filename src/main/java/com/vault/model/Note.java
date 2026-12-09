package com.vault.model;

public class Note {
    public int noteId;
    public int ownerId;
    public String content;

    public Note(int noteId, int ownerId, String content) {
        this.noteId = noteId;
        this.ownerId = ownerId;
        this.content = content;
    }
}