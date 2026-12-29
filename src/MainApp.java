import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class MainApp {

    public static void main(String[] args) {


        String urlBaseDeDonnees = "jdbc:mysql://localhost:3306/data_warehouse";
        String utilisateurBdD = "root";
        String motDePasseBdD = "password";

        String cheminFichierCsv = "ETL_Sales_Pipeline/netflix_titles.csv";
        String requeteSql = "INSERT INTO netflix_propres (show_id, type_media, title, release_year, rating) VALUES (?, ?, ?, ?, ?)";

        try (Connection connexion = DriverManager.getConnection(urlBaseDeDonnees, utilisateurBdD, motDePasseBdD);
             PreparedStatement preparedStatement = connexion.prepareStatement(requeteSql);
             BufferedReader br = new BufferedReader(new FileReader(cheminFichierCsv))) {

            String ligne = "";
            br.readLine(); // N9ez Header

            int compteurBatch = 0;

            while ((ligne = br.readLine()) != null) {
                // Regex split bach y-gérer les virgules li wost l'paranthèses/guillemets
                String[] data = ligne.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");

                if (data.length < 9) continue; // Skip lines na9sin

                String showId = data[0].replace("\"", "").trim();
                String typeMedia = data[1].replace("\"", "").trim();
                String title = data[2].replace("\"", "").trim();
                String yearStr = data[7].replace("\"", "").trim();
                String rating = data[8].replace("\"", "").trim();

                // TRANSFORM: Validation
                if (showId.isEmpty() || title.isEmpty()) continue;

                try {
                    int releaseYear = Integer.parseInt(yearStr);

                    // LOAD
                    preparedStatement.setString(1, showId);
                    preparedStatement.setString(2, typeMedia);
                    preparedStatement.setString(3, title);
                    preparedStatement.setInt(4, releaseYear);
                    preparedStatement.setString(5, rating);

                    preparedStatement.addBatch();
                    compteurBatch++;

                } catch (NumberFormatException e) {
                   System.out.println("Ligne rejetée à cause de: " +e.getMessage());
                }
            }

            if (compteurBatch > 0) {
                preparedStatement.executeBatch();
                System.out.println(" NETFLIX ETL DATASET SALAT! Tzadet " + compteurBatch + " ligne f MySQL!");
            }

        } catch (Exception e) {
            e.printStackTrace();

        }
    }
}