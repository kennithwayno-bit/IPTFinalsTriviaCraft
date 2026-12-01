package com.triviacraft.app.data.model;

import java.util.ArrayList;
import java.util.List;

public class StarterDecksFactory {

    public static List<Deck> createStarterDecks() {
        List<Deck> starterDecks = new ArrayList<>();

        // 1. Web Dev Basics
        List<Question> webDevQuestions = new ArrayList<>();
        webDevQuestions.add(new Question("q1", "What does HTML stand for?",
                "Hyper Text Markup Language", "High Tech Main Language",
                "Hyper Transfer Mode Link", "Home Tool Markup Logic", "A", "It defines web page structure"));
        webDevQuestions.add(new Question("q2", "Which CSS property changes text color?",
                "font-color", "color", "text-style", "background-color", "B", "Direct color property"));
        webDevQuestions.add(new Question("q3", "Which keyword declares a block-scoped variable in JS?",
                "var", "let", "define", "set", "B", "Introduced in ES6 alongside const"));
        webDevQuestions.add(new Question("q4", "What does DOM stand for?",
                "Data Object Method", "Document Object Model",
                "Desktop Oriented Mode", "Digital Options Matrix", "B", "Tree representation of HTML nodes"));
        webDevQuestions.add(new Question("q5", "Which HTTP method is typically used to create data?",
                "GET", "POST", "DELETE", "FETCH", "B", "Used to submit data to a server"));

        Deck webDevDeck = new Deck("starter_web_dev", "Web Dev Basics", "PROGRAMMING", "green", webDevQuestions);
        webDevDeck.setBestScore(0);
        starterDecks.add(webDevDeck);

        // 2. World Capitals
        List<Question> geoQuestions = new ArrayList<>();
        geoQuestions.add(new Question("q1", "What is the capital of France?",
                "Berlin", "Madrid", "Paris", "Rome", "C", "City of Light"));
        geoQuestions.add(new Question("q2", "What is the capital of Japan?",
                "Tokyo", "Kyoto", "Osaka", "Seoul", "A", "Bustling metropolis in East Asia"));
        geoQuestions.add(new Question("q3", "What is the capital of Canada?",
                "Toronto", "Vancouver", "Ottawa", "Montreal", "C", "Located in Ontario"));
        geoQuestions.add(new Question("q4", "What is the capital of Australia?",
                "Sydney", "Canberra", "Melbourne", "Brisbane", "B", "Planned inland capital city"));
        geoQuestions.add(new Question("q5", "What is the capital of Brazil?",
                "Rio de Janeiro", "São Paulo", "Brasília", "Salvador", "C", "Inaugurated in 1960"));

        Deck geoDeck = new Deck("starter_capitals", "World Capitals", "GEOGRAPHY", "blue", geoQuestions);
        geoDeck.setBestScore(0);
        starterDecks.add(geoDeck);

        // 3. Science Blitz
        List<Question> scienceQuestions = new ArrayList<>();
        scienceQuestions.add(new Question("q1", "What chemical element has the symbol 'O'?",
                "Gold", "Oxygen", "Osmium", "Hydrogen", "B", "Essential for human respiration"));
        scienceQuestions.add(new Question("q2", "What speed is roughly 300,000 km/s?",
                "Sound", "Light", "Earth Orbit", "Solar Wind", "B", "Speed in a vacuum"));
        scienceQuestions.add(new Question("q3", "What is the powerhouse of the cell?",
                "Nucleus", "Ribosome", "Mitochondria", "Golgi Apparatus", "C", "Generates ATP energy"));
        scienceQuestions.add(new Question("q4", "What is the chemical formula for water?",
                "H2O", "CO2", "NaCl", "O2", "A", "Two Hydrogen, One Oxygen"));
        scienceQuestions.add(new Question("q5", "How many planets are in our solar system?",
                "7", "8", "9", "10", "B", "Pluto was reclassified in 2006"));

        Deck scienceDeck = new Deck("starter_science", "Science Blitz", "SCIENCE", "purple", scienceQuestions);
        scienceDeck.setBestScore(0);
        starterDecks.add(scienceDeck);

        return starterDecks;
    }
}
