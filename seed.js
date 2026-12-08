const mongoose = require('mongoose');
const Word = require('./models/Word');
const LearningPath = require('./models/LearningPath');

const MONGO_URI = 'mongodb+srv://donyagh2580_db_user:Dxnyx20042005@cluster0.jcbb3wa.mongodb.net/CompLexDB?retryWrites=true&w=majority';

const sampleWords = [
    { englishWord: "Algorithm", definition: "A process or set of rules to be followed in calculations.", example: "We need a better algorithm to sort this data.", category: "Programming", difficulty: "Intermediate" },
    { englishWord: "Array", definition: "A data structure consisting of a collection of elements.", example: "The array contains 10 numbers.", category: "Data Structures", difficulty: "Beginner" },
    { englishWord: "Database", definition: "A structured set of data held in a computer.", example: "MongoDB is a popular NoSQL database.", category: "Databases", difficulty: "Beginner" },
    { englishWord: "Variable", definition: "A named place that stores a value.", example: "The variable called score stores the points.", category: "Programming", difficulty: "Beginner" },
    { englishWord: "Loop", definition: "A set of instructions that repeats until a condition is met.", example: "A loop prints the word hello five times.", category: "Programming", difficulty: "Beginner" }
];

const seedDatabase = async () => {
    try {
        await mongoose.connect(MONGO_URI);
        console.log('✅ Connected to DB');

        await Word.deleteMany();
        await LearningPath.deleteMany();
        console.log('🗑️ Old data cleared');

        const insertedWords = await Word.insertMany(sampleWords);
        console.log('🌱 Words added');

        await LearningPath.create({
            title: "The Programming Process",
            description: "Learn the basics of programming",
            category: "Programming",
            words: insertedWords.map(w => w._id), // ✅ اتصال کلمات
            steps: [
                { title: "Reading", type: "Reading", xpReward: 30 },
                { title: "Word Practice", type: "Practice", xpReward: 30 },
                { title: "Review", type: "Review", xpReward: 30 },
                { title: "Quiz", type: "Quiz", xpReward: 50 }
            ]
        });
        console.log('🌱 Learning Path added with words');

        process.exit();
    } catch (error) {
        console.error('❌ Error', error.message);
        process.exit(1);
    }
};

seedDatabase();