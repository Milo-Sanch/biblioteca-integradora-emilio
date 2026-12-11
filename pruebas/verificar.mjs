import assert from 'node:assert/strict';

const api = (process.env.API_URL ?? 'http://localhost:8080').replace(/\/$/, '');
const auxiliar = (process.env.MULTAS_URL ?? 'http://localhost:8081').replace(/\/$/, '');
const usuario = process.env.API_USER ?? 'emilio';
const contrasena = process.env.API_PASSWORD ?? 'biblioteca-demo';
const autorizacion = 'Basic ' + Buffer.from(`${usuario}:${contrasena}`).toString('base64');
const libro = { titulo: `Prueba Node ${new Date().toISOString()}`, seccion: 'INFANTIL', autorId: 1 };

async function verificar(etiqueta, url, esperado, opciones) {
    const respuesta = await fetch(url, { ...opciones, signal: AbortSignal.timeout(10000) });
    assert.equal(respuesta.status, esperado, etiqueta);
    console.log(`${respuesta.status} ${etiqueta}`);
    return respuesta;
}

function post(datos, auth) {
    const headers = { 'Content-Type': 'application/json' };
    if (auth) headers.Authorization = auth;
    return { method: 'POST', headers, body: JSON.stringify(datos) };
}

const lista = await (await verificar('GET /libros sin credenciales', `${api}/libros`, 200)).json();
assert.ok(lista.length > 0);

if (process.argv.includes('--sin-multas')) {
    assert.ok(lista.every(libro => !Object.hasOwn(libro, 'multaPorDia')));
    console.log('El catálogo respondió sin multaPorDia.');
} else {
    const multa = await (await verificar('GET /multas (Infantil, 3 días)',
        `${auxiliar}/multas?seccion=INFANTIL&dias=3`, 200)).json();
    assert.deepEqual(multa, { multaPorDia: 3, multaTotal: 9 });
    await verificar('GET /multas (días inválidos)', `${auxiliar}/multas?seccion=INFANTIL&dias=-1`, 400);

    const detalle = await (await verificar('GET /libros/1', `${api}/libros/1`, 200)).json();
    assert.equal(detalle.multaPorDia, 3);
    await verificar('GET libro inexistente', `${api}/libros/9007199254740991`, 404);

    const relacion = await (await verificar('GET /autores/1/libros', `${api}/autores/1/libros`, 200)).json();
    assert.ok(relacion.length > 0 && relacion.every(libro => libro.autorId === 1));
    await verificar('GET libros de autor inexistente', `${api}/autores/9007199254740991/libros`, 404);

    const autores = await (await verificar('GET /autores', `${api}/autores`, 200)).json();
    assert.ok(autores.some(autor => autor.id === 1 && autor.libros.some(libro => libro.id === 1)));
    assert.ok(Array.isArray(autores.find(autor => autor.id === 3)?.libros));

    await verificar('POST sin credenciales', `${api}/libros`, 401, post(libro));
    const incorrecta = 'Basic ' + Buffer.from(`${usuario}:${contrasena}-incorrecta`).toString('base64');
    await verificar('POST con credenciales incorrectas', `${api}/libros`, 401, post(libro, incorrecta));
    await verificar('POST sin título', `${api}/libros`, 400, post({ ...libro, titulo: '' }, autorizacion));
    await verificar('POST con autor inexistente', `${api}/libros`, 400,
        post({ ...libro, autorId: 9007199254740991 }, autorizacion));

    const alta = await verificar('POST con credenciales correctas', `${api}/libros`, 201, post(libro, autorizacion));
    const creado = await alta.json();
    assert.equal(creado.titulo, libro.titulo);
    assert.equal(creado.multaPorDia, 3);
    assert.equal(alta.headers.get('location'), `/libros/${creado.id}`);
    const guardado = await (await verificar('GET del libro creado', `${api}/libros/${creado.id}`, 200)).json();
    assert.deepEqual(guardado, creado);
    console.log(`Pruebas correctas. Libro creado con ID ${creado.id}.`);
}
