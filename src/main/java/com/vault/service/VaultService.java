package com.vault.service;

import com.vault.model.Note;
import com.vault.model.User;
import java.util.ArrayList;
import java.util.List;

public class VaultService {
    private final List<User> users = new ArrayList<>();
    private final List<Note> notes = new ArrayList<>();

    public VaultService() {
        // Tạo sẵn 2 tài khoản mẫu để test
        users.add(new User(1, "dung", "123456", "USER"));
        users.add(new User(2, "admin", "admin123", "ADMIN"));

        // Tạo sẵn 1 ghi chú bí mật của admin
        notes.add(new Note(101, 2, "Bi mat quoc gia: Mat khau wifi la 88888888"));
    }

    public User authenticate(String username, String password) {
        for (User u : users) {
            if (u.username.equals(username) && u.password.equals(password)) {
                return u;
            }
        }
        return null;
    }

    public Note addNote(int ownerId, String content) {
        int newId = 100 + notes.size() + 1;
        Note note = new Note(newId, ownerId, content);
        notes.add(note);
        return note;
    }

    public Note getNoteById(int noteId) {
        for (Note n : notes) {
            if (n.noteId == noteId) return n;
        }
        return null;
    }

    public List<User> getAllUsers(){
        return users;
    }
}