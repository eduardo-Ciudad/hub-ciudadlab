UPDATE exercicio e
SET ativo = false
WHERE e.codigo_catalogo IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM ficha_treino_exercicio f WHERE f.exercicio_id = e.id)
  AND NOT EXISTS (SELECT 1 FROM serie_realizada s WHERE s.exercicio_id = e.id);

INSERT INTO exercicio (codigo_catalogo, nome, nome_pt, grupo_muscular, equipamento, categoria) VALUES
    ('hub_supino_inclinado_halter', 'Incline Dumbbell Press', 'Supino inclinado com halter', 'PEITO', 'HALTER', 'FORCA'),
    ('hub_supino_reto_barra', 'Barbell Bench Press', 'Supino reto', 'PEITO', 'BARRA', 'FORCA'),
    ('hub_crucifixo_maquina', 'Pec Deck Fly', 'Crucifixo na máquina', 'PEITO', 'MAQUINA', 'FORCA'),
    ('hub_triceps_frances_polia', 'Overhead Cable Triceps Extension', 'Tríceps francês na polia', 'TRICEPS', 'CABO', 'FORCA'),
    ('hub_triceps_polia_barra_w', 'Cable Triceps Pushdown with EZ Bar', 'Tríceps na polia com barra W', 'TRICEPS', 'CABO', 'FORCA'),
    ('hub_elevacao_lateral_halter', 'Dumbbell Lateral Raise', 'Elevação lateral', 'OMBROS', 'HALTER', 'FORCA'),
    ('hub_puxada_aberta', 'Wide-Grip Lat Pulldown', 'Puxada aberta', 'DORSAIS', 'CABO', 'FORCA'),
    ('hub_remada_curvada_barra', 'Bent Over Barbell Row', 'Remada curvada', 'MEIO_COSTAS', 'BARRA', 'FORCA'),
    ('hub_pullover_polia', 'Cable Pullover', 'Pull over na polia', 'DORSAIS', 'CABO', 'FORCA'),
    ('hub_rosca_banco_inclinado', 'Incline Dumbbell Curl', 'Rosca no banco inclinado', 'BICEPS', 'HALTER', 'FORCA'),
    ('hub_rosca_scott_maquina', 'Machine Preacher Curl', 'Rosca Scott na máquina', 'BICEPS', 'MAQUINA', 'FORCA'),
    ('hub_agachamento_smith', 'Smith Machine Squat', 'Agachamento no Smith', 'QUADRICEPS', 'MAQUINA', 'FORCA'),
    ('hub_leg_press', 'Leg Press', 'Leg press', 'QUADRICEPS', 'MAQUINA', 'FORCA'),
    ('hub_cadeira_extensora', 'Leg Extension', 'Cadeira extensora', 'QUADRICEPS', 'MAQUINA', 'FORCA'),
    ('hub_cadeira_flexora_sentada', 'Seated Leg Curl', 'Cadeira flexora sentada', 'POSTERIOR_COXA', 'MAQUINA', 'FORCA'),
    ('hub_cadeira_adutora', 'Hip Adduction Machine', 'Cadeira adutora', 'ADUTORES', 'MAQUINA', 'FORCA'),
    ('hub_panturrilha_leg_press', 'Calf Press on Leg Press', 'Panturrilha no leg press 90', 'PANTURRILHA', 'MAQUINA', 'FORCA');