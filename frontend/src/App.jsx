import { useEffect, useState } from "react";
import {api, setAuth} from './api';

const CATEGORIES = ['GARBAGE','ELECTRICITY','WATER','ROADS','OTHER'];
const STATUSES = ['OPEN','IN_PROGRESS','RESOLVED'];
const ROLES = ['CITIZEN', 'OFFICER','ADMIN'];
const label = s => s[0] + s.slice(1).toLowerCase().replace('_'," ");
const options = list => list.map(v => <option key={v} value={v}>{label(v)}</option>);
const formData = e => {e.preventDefault(); return Object.fromEntries(new FormData(e.target));};

export default function App(){
  const[user, setUser] = useState(null);
  return user
  ? <Dashboard user = {user} logout = {() => {setAuth(null); setUser(null);}} />
  : <Login onLogin={setUser} />;
}

function Login({onLogin}){
  const[signup, setSignup] = useState(false);
  const[error, setError] = useState('');

  async function submit(e){
    const d = formData(e);
    try{
      setAuth(null);
      if(signup) await api('/register','POST', d);
      setAuth(d.username, d.password);
      onLogin(await api('/me'));
    }
    catch(err){
      setError(err.message);
    }

  }

  return(
    <main className ="login">
      <h1> Smart City - Issue Tracker </h1>
      <form onSubmit={submit}>
        <input name = "username" placeholder="Username" required />
        <input name = "password" placeholder="Password" type="password" minLength={8} required/>
        <button> {signup ? 'Create Account' : 'Log in' } </button>
      </form>
      {error && <p role="alert"> {error} </p>}
      <button className="link" onClick={() => setSignup(!signup)}>
        {signup ? 'I already have an account': 'Create a citizen account'}
        
      </button>
      
    </main>
  );
}

function Dashboard({user,logout}){
  const [issues, setIssues] = useState([]);
  const[error, setError] = useState('');
  const load = () => api(`/issues`).then(setIssues).catch(e => setError(e.message));
  useEffect( () => {load(); }, []);
  const run = promise => promise.then(() => {setError (' '); load();})

  function report(e){
    const form = e.target;
    run(api(`/issues`,'POST', formData(e)) .then(() => form.reset()));

  }

  const shown = user.role === 'OFFICER' ? [user.department]: CATEGORIES;
  
  return(
    <main>
      <header>
        <h1> City Issues </h1>
        <span> {user.username}, {label(user.role)} <button onClick={logout}> Log out </button></span>

      </header>
      {error && <p role = "alert"> {error} </p>}

      <section className="stats">
        {STATUSES. map(s => (
          <div key={s} className = {s}>
            <b> {issues.filter(i => i.status === s). length }</b> {label(s)} </div>
            ))}

      </section>

      {user.role === 'CITIZEN' && (
        <form className= "report" onSubmit={report}>
          <input name= "title" placeholder = "What is wrong?" maxLength={200} required />
          <input name="location" placeholder="Where is it?" required />
          <select name="category"> {options(CATEGORIES)} </select>
          <input name="description" placeholder="Details" maxLength={1000} />
          <button> Report issues </button>
        </form>
      )}

      {shown.map(c => (
        <IssueTable key={c} category = {c} 
        rows = {issues.filter(i => i.category === c)}
        canEdit={user.role !== 'CITIZEN'}
        onStatus={(id, status) => run(api('/issues/${id}', 'PATCH', {status}))} />
      ))}

      {user.role === 'ADMIN' && <Users />}
    </main>
  );

}

function IssueTable({category, rows, canEdit, onStatus}){
  return(
    <section>
    <h2> {label(category)} ({rows.length})</h2>
    {rows.length === 0 ? <p> No issues in this category. </p> : (
      <div className="scroll">
      <table>
      <thead>
      <tr> <th> ID </th> <th> Issue </th> <th> Location </th> <th> Reported by </th> <th> Date </th> <th> Status </th></tr>
      </thead>
      <tbody>
      {rows.map(i => (
        <tr key = {i.id}>
          <td> {i.id} </td>
          <td> {i.title} <small> {i.description}</small></td>
          <td> {i.location} </td>
          <td> {i.reporter.username} </td>
          <td> {new Date(i.createdAt).toLocaleDateString()}</td>
          <td className = {i.status}> 
            {canEdit 
            ?<select value = {i.status} onChange = {e => onStatus(i.id,e.target.value)}> 
            {options(STATUSES)} </select>
            :label(i.status)} 
          </td>
        </tr>
      ))}
      </tbody></table>
      </div>
    )}
  </section>
  );
}

function Users(){
  const[users, setUsers] = useState([]);
  const [error, setError]= useState('');
  const load = () => api(`/admin/users`).then(setUsers).catch(e => setError(e.message));
  useEffect(() => {load(); }, []);

  const save = (id,e) => {
    const d = formData(e);
    api(`/admin/users/${id}`, 'PATCH', {...d, department: d.department || null})
    .then(() => {setError(''); load(); })
    .catch(err => setError(err.message));
  };

  return(
    <section>
      <h2> Users </h2>
      {error && <p role="alert"> {error} </p>}
      {users.map(u => (
        <form key={u.id} onSubmit={e=> save(u.id,e)}>
          <b> {u.username} </b>
          <select name="role" defaultValue ={u.role}> {options(ROLES)} </select>
          <select name="department" defaultValue ={u.department || ''}>
            <option value=""> No department </option>
            {options(CATEGORIES)}
          </select>
          <button> Save </button>
        </form>
      ))}
    </section>
    
  );
}
