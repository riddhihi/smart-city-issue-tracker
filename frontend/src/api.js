let auth = null;

export const setAuth = (user, password) => {
    auth = user
    ? 'Basic ' + btoa(String.fromCharCode(...new TextEncoder().encode(`${user}:${password}`)))
    : null;

};

export async function api(path,method = 'GET', body){
    const headers = { 'Content-Type': 'application/json'};
    if(auth) headers.Authorization = auth;
    const res = await fetch('/api' + path, {
        method,
        headers,
        body: body && JSON.stringify(body),
    });
    if(!res.ok){
        throw new Error(res.status == 401 ? 'Wrong username or password': 'Request failed (${res.status})');
    }
    return res.json();
}