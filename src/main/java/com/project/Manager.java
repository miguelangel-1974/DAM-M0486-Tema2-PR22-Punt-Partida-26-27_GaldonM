package com.project;

import java.util.Collection;
import java.util.List;
import java.util.Set;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

// Classe amb totes les operacions CRUD (Create, Read, Update, Delete) amb Hibernate
public class Manager {

    // Única per a tota l'aplicació: s'encarrega de crear les sessions
    private static SessionFactory factory;

    // Es crea un sol cop en arrencar. La connexió surt de hibernate.properties
    public static void createSessionFactory() {
        factory = new Configuration()                // llegeix hibernate.properties
                .addAnnotatedClass(Ciutat.class)     // entitats amb anotacions JPA
                .addAnnotatedClass(Ciutada.class)
                .buildSessionFactory();
    }

    public static void close() {
        factory.close();
    }

    // ---------- CREATE ----------

    public static Ciutat addCiutat(String nom, String pais, int poblacio) {
        try (Session session = factory.openSession()) {   // la sessió es tanca sola
            Transaction tx = session.beginTransaction();
            try {
                Ciutat ciutat = new Ciutat(nom, pais, poblacio);
                session.persist(ciutat);
                tx.commit();                              // aquí es desen els canvis
                return ciutat;
            } catch (Exception e) {
                tx.rollback();                            // desfà els canvis
                throw e;
            }
        }
    }

    public static Ciutada addCiutada(String nom, String cognom, int edat) {
        try (Session session = factory.openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                Ciutada ciutada = new Ciutada(nom, cognom, edat);
                session.persist(ciutada);
                tx.commit();
                return ciutada;
            } catch (Exception e) {
                tx.rollback();
                throw e;
            }
        }
    }

    // ---------- READ ----------

    // Retorna tots els objectes d'una classe (where és opcional, per exemple "edat > 30")
    public static <T> List<T> listCollection(Class<T> clazz, String where) {
        try (Session session = factory.openSession()) {
            String hql = "FROM " + clazz.getSimpleName();
            if (where != null && !where.isEmpty()) {
                hql += " WHERE " + where;
            }
            List<T> llista = session.createQuery(hql, clazz).list();

            // Els ciutadans d'una ciutat són LAZY: els carreguem abans de tancar la sessió
            for (T obj : llista) {
                if (obj instanceof Ciutat) {
                    ((Ciutat) obj).getCiutadans().size();
                }
            }
            return llista;
        }
    }

    // Retorna una ciutat amb els seus ciutadans ja carregats
    public static Ciutat getCiutatWithCiutadans(long ciutatId) {
        try (Session session = factory.openSession()) {
            Ciutat ciutat = session.find(Ciutat.class, ciutatId);
            if (ciutat != null) {
                ciutat.getCiutadans().size();   // força la consulta dels ciutadans (LAZY)
            }
            return ciutat;
        }
    }

    // Passa una col·lecció a text, un element per línia
    public static String collectionToString(Class<?> clazz, Collection<?> collection) {
        String txt = "";
        for (Object obj : collection) {
            if (!txt.isEmpty()) {
                txt += "\n";
            }
            txt += obj.toString();
        }
        return txt;
    }

    // ---------- UPDATE ----------

    public static void updateCiutat(long ciutatId, String nom, String pais, int poblacio, Set<Ciutada> ciutadans) {
        try (Session session = factory.openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                Ciutat ciutat = session.find(Ciutat.class, ciutatId);
                if (ciutat != null) {
                    // Amb dirty checking no cal cap update(): n'hi ha prou amb els setters
                    ciutat.setNom(nom);
                    ciutat.setPais(pais);
                    ciutat.setPoblacio(poblacio);

                    // Afegim els ciutadans a la ciutat (actualitzant els dos costats)
                    if (ciutadans != null) {
                        for (Ciutada c : ciutadans) {
                            Ciutada ciutada = session.find(Ciutada.class, c.getCiutadaId());
                            if (ciutada != null) {
                                ciutat.addCiutada(ciutada);
                            }
                        }
                    }
                }
                tx.commit();
            } catch (Exception e) {
                tx.rollback();
                throw e;
            }
        }
    }

    public static void updateCiutada(long ciutadaId, String nom, String cognom, int edat) {
        try (Session session = factory.openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                Ciutada ciutada = session.find(Ciutada.class, ciutadaId);
                if (ciutada != null) {
                    ciutada.setNom(nom);
                    ciutada.setCognom(cognom);
                    ciutada.setEdat(edat);
                }
                tx.commit();
            } catch (Exception e) {
                tx.rollback();
                throw e;
            }
        }
    }

    // ---------- DELETE ----------

    // Esborra qualsevol entitat a partir de la seva classe i el seu id
    public static void delete(Class<?> clazz, long id) {
        try (Session session = factory.openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                Object obj = session.find(clazz, id);
                if (obj != null) {
                    session.remove(obj);
                }
                tx.commit();
            } catch (Exception e) {
                tx.rollback();
                throw e;
            }
        }
    }
}
