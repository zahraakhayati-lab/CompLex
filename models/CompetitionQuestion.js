const mongoose = require('mongoose');

const competitionQuestionSchema = new mongoose.Schema({
    question: { type: String, required: true },
    options: [{ type: String, required: true }],
    correctAnswer: { type: String, required: true }, 
    category: { type: String } 
}, { timestamps: true });

module.exports = mongoose.model('CompetitionQuestion', competitionQuestionSchema);