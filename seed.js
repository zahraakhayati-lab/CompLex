const mongoose = require('mongoose');
const Word = require('./models/Word');
const LearningPath = require('./models/LearningPath');
const CompetitionQuestion = require('./models/CompetitionQuestion');

const MONGO_URI = 'mongodb+srv://donyagh2580_db_user:Dxnyx20042005@cluster0.jcbb3wa.mongodb.net/CompLexDB?retryWrites=true&w=majority';

const sampleWords = [
    { englishWord: "Algorithm", definition: "A process or set of rules.", example: "We need a better algorithm.", category: "Programming", difficulty: "Intermediate" },
    { englishWord: "Array", definition: "A data structure holding elements.", example: "The array contains 10 numbers.", category: "Data Structures", difficulty: "Beginner" },
    { englishWord: "Database", definition: "A structured set of data.", example: "MongoDB is a NoSQL database.", category: "Databases", difficulty: "Beginner" }
];

const sampleQuestions = [
    { question: "Which word means 'Repeats a task'?", options: ["bug", "loop", "input", "compiler"], correctAnswer: "loop" },
    { question: "Which word means 'A mistake in the code'?", options: ["function", "variable", "bug", "loop"], correctAnswer: "bug" },
    { question: "Which word means 'Stores a value'?", options: ["variable", "compiler", "input", "algorithm"], correctAnswer: "variable" },
    { question: "Which word means 'A reusable block of code'?", options: ["loop", "input", "bug", "function"], correctAnswer: "function" },
    { question: "Which word means 'Translates code for the computer'?", options: ["compiler", "loop", "variable", "function"], correctAnswer: "compiler" },
    { question: "Which word means 'Data going into a program'?", options: ["bug", "input", "loop", "compiler"], correctAnswer: "input" },
    { question: "What is 'A list of steps that solves a problem'?", options: ["variable", "algorithm", "loop", "bug"], correctAnswer: "algorithm" },
    { question: "Finding and fixing mistakes is called…", options: ["compiling", "debugging", "looping", "planning"], correctAnswer: "debugging" }
];

const seedDatabase = async () => {
    try {
        await mongoose.connect(MONGO_URI);
        console.log('✅ Connected to DB');

        await Word.deleteMany();
        await LearningPath.deleteMany();
        await CompetitionQuestion.deleteMany();
        console.log('🗑️ Old data cleared');

        const insertedWords = await Word.insertMany(sampleWords);
        console.log('🌱 Words added');

        await LearningPath.create({
            title: "The Programming Process",
            description: "Learn the basics of programming",
            category: "Programming",
            words: insertedWords.map(w => w._id),
            steps: [
                { title: "Reading", type: "Reading", xpReward: 30 },
                { title: "Word Practice", type: "Practice", xpReward: 30 },
                { title: "Review", type: "Review", xpReward: 30 },
                { title: "Quiz", type: "Quiz", xpReward: 50 }
            ]
        });
        console.log('🌱 Learning Path added with words');

        await CompetitionQuestion.insertMany(sampleQuestions);
        console.log('🌱 Competition questions added');

        process.exit();
    } catch (error) {
        console.error('❌ Error', error.message);
        process.exit(1);
    }
};

seedDatabase();