const mongoose = require('mongoose');

const dictionaryWordSchema = new mongoose.Schema({
    englishWord: {
        type: String,
        required: true,
        trim: true,
        unique: true
    },
    definition: {
        type: String,
        required: true,
        trim: true
    },
    example: {
        type: String,
        default: '',
        trim: true
    },
    category: {
        type: String,
        default: 'General',
        trim: true
    },
    difficulty: {
        type: String,
        enum: ['Beginner', 'Intermediate', 'Advanced'],
        default: 'Beginner'
    },
    partOfSpeech: {
        type: String,
        enum: ['noun', 'verb', 'adj', 'adv', 'preposition', 'conjunction', 'pronoun', 'interjection'],
        default: 'noun'
    },
    pronunciation: {
        type: String,
        default: ''
    },
    synonyms: {
        type: [String],
        default: []
    },
    antonyms: {
        type: [String],
        default: []
    }
}, { timestamps: true });

dictionaryWordSchema.index({ englishWord: 1 });
dictionaryWordSchema.index({ category: 1 });
dictionaryWordSchema.index({ difficulty: 1 });

module.exports = mongoose.model('DictionaryWord', dictionaryWordSchema);