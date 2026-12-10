package com.vault;

import com.sun.net.httpserver.HttpServer;
import com.vault.handler.AdminHandler;
import com.vault.handler.LoginHandler;
import com.vault.handler.NoteHandler;
import com.vault.service.VaultService;

import java.io.IOException;
import java.net.InetSocketAddress;

public class Main {
    public static void main(String[] args) throws IOException{
        VaultService vaultService = new VaultService();


        //tao httpserver listening
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);


        //gan cac endpoint vao tung handler tuong ung
        server.createContext("/login", new LoginHandler(vaultService));
        server.createContext("/notes", new NoteHandler(vaultService));
        server.createContext("/admin/users", new AdminHandler(vaultService));

        //khoi chay server
        server.setExecutor(null);
        server.start();
        System.out.println("SERVER IS RUNNING ON PORT 8080");
    }
}
