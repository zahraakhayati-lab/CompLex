const express = require('express');
const router = express.Router();
const competitionController = require('../controllers/competitionController');

router.get('/questions', competitionController.getCompetitionQuestions);
router.post('/submit', competitionController.submitCompetitionResult);

module.exports = router;