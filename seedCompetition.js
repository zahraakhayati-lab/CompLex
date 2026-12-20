const mongoose = require('mongoose');
const CompetitionQuestion = require('./models/CompetitionQuestion');

const MONGO_URI = 'mongodb+srv://donyagh2580_db_user:Dxnyx20042005@cluster0.jcbb3wa.mongodb.net/CompLexDB?retryWrites=true&w=majority';

const sampleQuestions = [
    { question: 'Which word means "Repeats a task"?', options: ['bug', 'loop', 'input', 'compiler'], correctAnswer: 'loop' },
    { question: 'Which word means "A mistake in the code"?', options: ['function', 'variable', 'bug', 'loop'], correctAnswer: 'bug' },
    { question: 'Which word means "Stores a value"?', options: ['variable', 'compiler', 'input', 'algorithm'], correctAnswer: 'variable' },
    { question: 'Which word means "A reusable block of code"?', options: ['loop', 'input', 'bug', 'function'], correctAnswer: 'function' },
    { question: 'Which word means "Translates code for the computer"?', options: ['compiler', 'loop', 'variable', 'function'], correctAnswer: 'compiler' },
    { question: 'What is "A list of steps that solves a problem"?', options: ['variable', 'algorithm', 'loop', 'bug'], correctAnswer: 'algorithm' },
    { question: 'Finding and fixing mistakes is called...', options: ['compiling', 'debugging', 'looping', 'planning'], correctAnswer: 'debugging' },
    { question: 'What does a developer do first?', options: ['Write the code', 'Test the program', 'Decide input and output', 'Fix the bugs'], correctAnswer: 'Decide input and output' },
    { question: 'Plain English that looks like code is...', options: ['Syntax', 'Pseudocode', 'A compiler', 'Output'], correctAnswer: 'Pseudocode' },
    { question: 'Why test a program with many inputs?', options: ['To catch bugs early', 'To make code shorter', 'To skip the plan', 'To avoid compilers'], correctAnswer: 'To catch bugs early' }
];

const seedCompetition = async () => {
    try {
        await mongoose.connect(MONGO_URI);
        console.log('Connected to database');

        await CompetitionQuestion.deleteMany();
        console.log('Previous questions deleted');

        await CompetitionQuestion.insertMany(sampleQuestions);
        console.log('Competition questions added successfully');

        process.exit();
    } catch (error) {
        console.error('Error:', error.message);
        process.exit(1);
    }
};

seedCompetition();