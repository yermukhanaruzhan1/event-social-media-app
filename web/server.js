const express = require('express');
const { Pool } = require('pg');
const path = require('path');

const app = express();
app.use(express.json());
app.use(express.static(__dirname));

const pool = new Pool({
    user: 'postgres',
    host: 'localhost',
    database: 'examdb',
    password: '1206',      // ← my password
    port: 5432
});

// GET all
app.get('/items', async (req, res) => {
    try {
        const r = await pool.query('SELECT * FROM event ORDER BY id');
        res.json(r.rows);
    } catch (e) { res.status(500).json({ error: e.message }); }
});

// GET by id
app.get('/items/:id', async (req, res) => {
    try {
        const r = await pool.query('SELECT * FROM event WHERE id=$1', [req.params.id]);
        res.json(r.rows[0] || null);
    } catch (e) { res.status(500).json({ error: e.message }); }
});

// POST create
app.post('/items', async (req, res) => {
    try {
        const { title, description, event_date, location, creator_id } = req.body;
        const r = await pool.query(
            'INSERT INTO event(title, description, event_date, location, creator_id) VALUES($1,$2,$3,$4,$5) RETURNING *',
            [title, description, event_date, location, creator_id]
        );
        res.status(201).json(r.rows[0]);
    } catch (e) { res.status(500).json({ error: e.message }); }
});

// PUT update
app.put('/items/:id', async (req, res) => {
    try {
        const { title, description, event_date, location, creator_id } = req.body;
        const r = await pool.query(
            'UPDATE event SET title=$1, description=$2, event_date=$3, location=$4, creator_id=$5 WHERE id=$6 RETURNING *',
            [title, description, event_date, location, creator_id, req.params.id]
        );
        res.json(r.rows[0]);
    } catch (e) { res.status(500).json({ error: e.message }); }
});

// DELETE
app.delete('/items/:id', async (req, res) => {
    try {
        await pool.query('DELETE FROM event WHERE id=$1', [req.params.id]);
        res.json({ ok: true });
    } catch (e) { res.status(500).json({ error: e.message }); }
});

// Home page
app.get('/', (req, res) => {
    res.sendFile(path.join(__dirname, 'index.html'));
});

app.listen(3000, () => {
    console.log('Server running: http://localhost:3000');
});