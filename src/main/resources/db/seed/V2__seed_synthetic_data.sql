-- SYNTHETIC DATA ONLY. No real people. Every account uses the demo password "nook-demo" (bcrypt hash below).
INSERT INTO room (code, name, type, capacity) VALUES
    ('A-1', 'Group study room A-1', 'STUDY_ROOM', 6),
    ('A-2', 'Group study room A-2', 'STUDY_ROOM', 6),
    ('A-3', 'Group study room A-3', 'STUDY_ROOM', 4),
    ('B-1', 'Group study room B-1', 'STUDY_ROOM', 8),
    ('B-2', 'Group study room B-2', 'STUDY_ROOM', 6),
    ('B-3', 'Group study room B-3', 'STUDY_ROOM', 4),
    ('LAB-1', 'Computer lab 1', 'COMPUTER_LAB', 20),
    ('LAB-2', 'Computer lab 2', 'COMPUTER_LAB', 16);

INSERT INTO app_user (username, display_name, password_hash, role) VALUES
    ('ayse',   'Ayşe (synthetic student)',   '$2a$10$/R.SIgPb.eRLoRFwN6H1l.SLP6.N/J/bARiaSgMQSRmqZFbOrOFUG', 'STUDENT'),
    ('mert',   'Mert (synthetic student)',   '$2a$10$/R.SIgPb.eRLoRFwN6H1l.SLP6.N/J/bARiaSgMQSRmqZFbOrOFUG', 'STUDENT'),
    ('zeynep', 'Zeynep (synthetic student)', '$2a$10$/R.SIgPb.eRLoRFwN6H1l.SLP6.N/J/bARiaSgMQSRmqZFbOrOFUG', 'STUDENT'),
    ('emre',   'Emre (synthetic student)',   '$2a$10$/R.SIgPb.eRLoRFwN6H1l.SLP6.N/J/bARiaSgMQSRmqZFbOrOFUG', 'STUDENT'),
    ('desk',   'Front desk (synthetic staff)', '$2a$10$/R.SIgPb.eRLoRFwN6H1l.SLP6.N/J/bARiaSgMQSRmqZFbOrOFUG', 'STAFF');
