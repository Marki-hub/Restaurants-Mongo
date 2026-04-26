/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.restaurantsmongo;

import com.mongodb.client.*;
import com.mongodb.client.model.*;
import java.util.ArrayList;
import java.util.Arrays;
import org.bson.Document;
import org.bson.conversions.Bson;

/**
 *
 * @author marki
 */
public class RestaurantsMongo {

    public static void main(String[] args) {
        MongoClient cliente = MongoClients.create("mongodb://localhost:27017/"); 
        MongoDatabase bd = cliente.getDatabase("restaurantsDB");
        MongoCollection<Document> coleccion =  bd.getCollection("restaurants");
        
        //1. INSERTAR UN SOLO DOCUMENTO
        
        Document document = new Document();
        document.append("name", "Café de la Plaza");
        document.append("stars", 4.3);
        document.append("categories", Arrays.asList(new String[]{"Café","Postres","Desayunos"}));
        
        coleccion.insertOne(document);

        //2. INSERTAR VARIOS DOCUMENTOS ADICIONALES

        ArrayList<Document> lista = new ArrayList<>();
        
        lista.add(new Document("name", "Espresso Express")
        .append("stars", 4.8)
        .append("categories", Arrays.asList(new String[]{"Café","Rápido","Takeaway"})));
        
        lista.add(new Document("name", "The Tea House")
        .append("stars", 3.9)
        .append("categories", Arrays.asList(new String[]{"Té","Infusiones","Postres"})));
        
        lista.add(new Document("name", "Morning Brew")
        .append("stars", 4.0)
        .append("categories", Arrays.asList(new String[]{"Café","Desayuno","Bakery"})));
        
        coleccion.insertMany(lista);

           //3. FILTROS PARA MOSTRAR
           for(Document d: coleccion.find(Filters.gte("stars", 4.5))){
            System.out.println(d.toJson());
        }
           for (Document d : coleccion.find(Filters.regex("name", "Café"))) {
               System.out.println(d.toJson());
        }
           for (Document d : coleccion.find(Filters.in("categroias", Arrays.asList("Postres")))) {
               System.out.println(d.toJson());
        }
        Bson filtro = Filters.and(Filters.gte("stars", 3), Filters.lte("stars", 4.3));
        
        for(Document d: coleccion.find(filtro)){
            System.out.println(d.toJson());
        }
        
        for (Document d : coleccion.find(Filters.regex("name", "^T"))) {
               System.out.println(d.toJson());
        }
        
        // 4. UPDATES
        coleccion.updateOne(Filters.eq("name","Morning Brew"), Updates.set("stars", 4.5));
        
        coleccion.updateMany(Filters.in("categories",Arrays.asList("Bakery","Desayuno")), Updates.inc("stars", 0.2));
        
        coleccion.updateOne(Filters.eq("name","Café de la Plaza"), Updates.combine(
                Updates.set("phone","555-111-2222"),
                Updates.set("open", "true")));
        
        // 5. DELETES
        coleccion.deleteOne(Filters.eq("name", "Espresso Express"));
        coleccion.deleteMany(Filters.lte("stars", 4));
        coleccion.deleteMany(Filters.in("categories",Arrays.asList("Takeaway","Infusiones")));
    }
}
