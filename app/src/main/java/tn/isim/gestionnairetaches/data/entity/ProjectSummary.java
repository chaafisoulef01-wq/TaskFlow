package tn.isim.gestionnairetaches.data.entity;

/** Résultat de la requête agrégée : projet + compteurs de tâches. */
public class ProjectSummary {
    public long id;
    public String name;
    public String description;
    public int totalTasks;
    public int doneTasks;
}
