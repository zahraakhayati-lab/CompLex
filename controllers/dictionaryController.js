const DictionaryWord = require('../models/DictionaryWord');

// GET /api/dictionary
exports.getAllWords = async (req, res) => {
    try {
        const { category, difficulty, partOfSpeech, search } = req.query;
        const filter = {};
        if (category) filter.category = category;
        if (difficulty) filter.difficulty = difficulty;
        if (partOfSpeech) filter.partOfSpeech = partOfSpeech;
        if (search) {
            filter.$or = [
                { englishWord: { $regex: search, $options: 'i' } },
                { definition: { $regex: search, $options: 'i' } }
            ];
        }
        const words = await DictionaryWord.find(filter).sort({ englishWord: 1 });
        res.status(200).json({ count: words.length, words });
    } catch (error) {
        res.status(500).json({ message: error.message });
    }
};

// GET /api/dictionary/random
exports.getRandomWord = async (req, res) => {
    try {
        const { category, difficulty } = req.query;
        const match = {};
        if (category) match.category = category;
        if (difficulty) match.difficulty = difficulty;

        const count = await DictionaryWord.countDocuments(match);
        if (count === 0) {
            return res.status(404).json({ message: 'No words found' });
        }
        const randomIndex = Math.floor(Math.random() * count);
        const word = await DictionaryWord.findOne(match).skip(randomIndex);
        res.status(200).json({ word });
    } catch (error) {
        res.status(500).json({ message: error.message });
    }
};

// GET /api/dictionary/random/multiple?limit=5
exports.getRandomWords = async (req, res) => {
    try {
        const limit = parseInt(req.query.limit) || 5;
        const { category, difficulty } = req.query;
        const match = {};
        if (category) match.category = category;
        if (difficulty) match.difficulty = difficulty;

        const words = await DictionaryWord.aggregate([
            { $match: match },
            { $sample: { size: limit } }
        ]);
        res.status(200).json({ count: words.length, words });
    } catch (error) {
        res.status(500).json({ message: error.message });
    }
};