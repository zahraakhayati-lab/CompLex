const mongoose = require('mongoose');
const Word = require('./models/Word');

const MONGO_URI = 'mongodb+srv://donyagh2580_db_user:Dxnyx20042005@cluster0.jcbb3wa.mongodb.net/CompLexDB?retryWrites=true&w=majority';

const sampleWords = [
    { englishWord: "Algorithm", definition: "A process or set of rules to be followed in calculations.", example: "We need a better algorithm to sort this data.", category: "Programming", difficulty: "Intermediate", partOfSpeech: "noun" },
    { englishWord: "Array", definition: "A data structure consisting of a collection of elements.", example: "The array contains 10 numbers.", category: "Data Structures", difficulty: "Beginner", partOfSpeech: "noun" },
    { englishWord: "Database", definition: "A structured set of data held in a computer.", example: "MongoDB is a popular NoSQL database.", category: "Databases", difficulty: "Beginner", partOfSpeech: "noun" },
    { englishWord: "Compiler", definition: "A program that converts instructions into machine code.", example: "The C++ compiler found an error.", category: "Programming", difficulty: "Intermediate", partOfSpeech: "noun" },
    { englishWord: "Encryption", definition: "The process of converting information into a code.", example: "End-to-end encryption keeps messages secure.", category: "Cybersecurity", difficulty: "Advanced", partOfSpeech: "noun" },
    { englishWord: "Variable", definition: "A storage location paired with an associated symbolic name.", example: "The variable holds the user's age.", category: "Programming", difficulty: "Beginner", partOfSpeech: "noun" },
    { englishWord: "Function", definition: "A block of organized, reusable code that performs a single, related action.", example: "This function calculates the sum.", category: "Programming", difficulty: "Beginner", partOfSpeech: "noun" },
    { englishWord: "Loop", definition: "A programming structure that repeats a sequence of instructions.", example: "The loop runs 10 times.", category: "Programming", difficulty: "Beginner", partOfSpeech: "noun" },
    { englishWord: "API", definition: "A set of rules that lets programs talk to each other.", example: "The weather API returns JSON data.", category: "Web Development", difficulty: "Intermediate", partOfSpeech: "noun" },
    { englishWord: "Agile", definition: "A way of building software in small steps, with frequent feedback.", example: "Our team uses Agile and ships small updates weekly.", category: "Software Engineering", difficulty: "Intermediate", partOfSpeech: "adj" },
    { englishWord: "Bandwidth", definition: "The maximum rate of data transfer across a given path.", example: "The video stream uses a lot of bandwidth.", category: "Computer Networks", difficulty: "Beginner", partOfSpeech: "noun" },
    { englishWord: "Cache", definition: "A high-speed data storage layer.", example: "The browser caches images for faster loading.", category: "Computer Architecture", difficulty: "Intermediate", partOfSpeech: "noun" },
    { englishWord: "Debugging", definition: "The process of finding and fixing bugs in a program.", example: "Debugging took us two hours.", category: "Programming", difficulty: "Beginner", partOfSpeech: "noun" },
    { englishWord: "Firewall", definition: "A network security system that monitors traffic.", example: "The firewall blocked the suspicious request.", category: "Cybersecurity", difficulty: "Intermediate", partOfSpeech: "noun" },
    { englishWord: "Kernel", definition: "The core that controls everything in the operating system.", example: "The kernel manages memory and processes.", category: "Operating Systems", difficulty: "Advanced", partOfSpeech: "noun" },
    { englishWord: "Protocol", definition: "A set of rules for communication between devices.", example: "HTTP is a protocol for web communication.", category: "Computer Networks", difficulty: "Intermediate", partOfSpeech: "noun" },
    { englishWord: "Query", definition: "A request for information from a database.", example: "The SQL query returned 50 rows.", category: "Databases", difficulty: "Beginner", partOfSpeech: "noun" },
    { englishWord: "Syntax", definition: "The rules that define how code must be written.", example: "This line has a syntax error.", category: "Programming", difficulty: "Beginner", partOfSpeech: "noun" },
    { englishWord: "Thread", definition: "A single sequence of executed instructions.", example: "The app runs the download in a background thread.", category: "Operating Systems", difficulty: "Intermediate", partOfSpeech: "noun" },
    { englishWord: "Vulnerability", definition: "A weakness that can be exploited by a threat.", example: "The security team patched the vulnerability.", category: "Cybersecurity", difficulty: "Advanced", partOfSpeech: "noun" }
];

const seedDatabase = async () => {
    try {
        await mongoose.connect(MONGO_URI);
        console.log('✅ Connected to DB');

        await Word.deleteMany();
        console.log('🗑️ Old data cleared');

        await Word.insertMany(sampleWords);
        console.log('🌱 Words added');

        process.exit();
    } catch (error) {
        console.error('❌ Error:', error.message);
        process.exit(1);
    }
};

seedDatabase();