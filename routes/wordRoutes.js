const express = require('express');
const router = express.Router();
const wordController = require('../controllers/wordController');

router.get('/search', wordController.searchWord);
router.get('/home', wordController.getHomeWords);
router.get('/all', wordController.getAllWords);
router.get('/categories', wordController.getCategories);
router.post('/save', wordController.saveWord);
router.get('/saved/:userId', wordController.getSavedWords);
router.get('/dashboard/:userId', wordController.getDashboardStats);
router.get('/:id', wordController.getWordDetails);

module.exports = router;