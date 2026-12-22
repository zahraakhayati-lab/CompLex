const express = require('express');
const router = express.Router();
const dictionaryController = require('../controllers/dictionaryController');

router.get('/', dictionaryController.getAllWords);
router.get('/random', dictionaryController.getRandomWord);
router.get('/random/multiple', dictionaryController.getRandomWords);

module.exports = router;