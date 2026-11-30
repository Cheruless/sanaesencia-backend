insert into clinica.especialidad (id, codigo, nombre, descripcion, precio_base, bloques_por_sesion, duracion_bloque_min) values
(1,'PSICOLOGIA','Psicología','Acompañamiento emocional y herramientas para el bienestar mental. Sesiones de 60 minutos orientadas a ansiedad, estrés y procesos personales.',45000,2,30),
(2,'TERAPIA_OCUPACIONAL','Terapia Ocupacional','Estimula la autonomía y las habilidades necesarias para la vida diaria. Ideal para niños y adultos en procesos de rehabilitación.',40000,1,30),
(3,'FONOAUDIOLOGIA','Fonoaudiología','Evaluación y tratamiento de la comunicación, lenguaje y deglución. Atención personalizada según cada etapa del desarrollo.',38000,1,30),
(4,'PSICOPEDAGOGIA','Psicopedagogía','Apoyo en dificultades de aprendizaje y estrategias de estudio. Orientación para estudiantes, familias y docentes.',35000,1,30),
(5,'NUTRICION','Nutrición','Planes alimentarios personalizados y educación nutricional. Enfoque en salud, rendimiento y relación sana con la comida.',30000,1,30),
(6,'MATRONA','Matrona','Salud integral de la mujer: control, planificación y acompañamiento. Espacio confiable para cada etapa de la vida.',35000,1,30),
(7,'QUIROPRAXIA','Quiropraxia','Alineación de la columna y alivio del dolor musculoesquelético. Técnicas suaves para postura, movilidad y bienestar físico.',50000,1,30),
(8,'MASOTERAPIA','Masoterapia / Masajes','Masajes terapéuticos para relajar músculos y liberar tensión. Sesiones de 60 minutos adaptadas a tus necesidades.',35000,2,30),
(9,'EVALUACIONES_NEURODESARROLLO','Evaluaciones del Neurodesarrollo','Evaluación integral del neurodesarrollo en niños. Identifica fortalezas y áreas de apoyo con informe profesional.',70000,2,30),
(10,'TERAPIA_FLORAL','Terapia Floral','Esencias florales para equilibrar emociones y estados de ánimo. Enfoque suave y natural del bienestar integral.',30000,1,30),
(11,'AROMATERAPIA','Aromaterapia','Uso terapéutico de aceites esenciales para relajar cuerpo y mente. Ideal para estrés, insomnio y tensión acumulada.',30000,1,30);

select setval(pg_get_serial_sequence('clinica.especialidad', 'id'), (select max(id) from clinica.especialidad));

insert into clinica.especialista (id, primer_nombre, segundo_nombre, apellido_paterno, apellido_materno, descripcion, email, telefono) values
('11111111-1111-1111-1111-111111111111','Camila','Andrea','Silva','Morales','Especialista en óleos esenciales y tratamientos holísticos.','camila.silva@sanaesencia.cl','+56 9 1234 5678'),
('22222222-2222-2222-2222-222222222222','Mateo','Ignacio','Rojas','Castro','Quiropráctico y masoterapeuta.','mateo.rojas@sanaesencia.cl','+56 9 8765 4321'),
('33333333-3333-3333-3333-333333333333','Valentina','Paz','Fuentes','Vargas','Psicóloga y terapeuta floral.','valentina.fuentes@sanaesencia.cl','+56 9 5555 1234'),
('44444444-4444-4444-4444-444444444444','Gonzalo','Andrés','Araya','López','Psicopedagogo y evaluador del neurodesarrollo.','gonzalo.araya@sanaesencia.cl','+56 9 4444 8888');

insert into clinica.especialista_especialidad (especialista_id, especialidad_id) values
('11111111-1111-1111-1111-111111111111',11),('11111111-1111-1111-1111-111111111111',10),
('22222222-2222-2222-2222-222222222222',7),('22222222-2222-2222-2222-222222222222',8),
('33333333-3333-3333-3333-333333333333',1),('33333333-3333-3333-3333-333333333333',10),
('44444444-4444-4444-4444-444444444444',4),('44444444-4444-4444-4444-444444444444',9);

insert into clinica.especialista_dia (especialista_id, dia_semana) values
('11111111-1111-1111-1111-111111111111',1),('11111111-1111-1111-1111-111111111111',2),('11111111-1111-1111-1111-111111111111',3),('11111111-1111-1111-1111-111111111111',4),('11111111-1111-1111-1111-111111111111',5),
('22222222-2222-2222-2222-222222222222',2),('22222222-2222-2222-2222-222222222222',4),('22222222-2222-2222-2222-222222222222',6),
('33333333-3333-3333-3333-333333333333',1),('33333333-3333-3333-3333-333333333333',3),('33333333-3333-3333-3333-333333333333',5),
('44444444-4444-4444-4444-444444444444',1),('44444444-4444-4444-4444-444444444444',2),('44444444-4444-4444-4444-444444444444',3),('44444444-4444-4444-4444-444444444444',4);
