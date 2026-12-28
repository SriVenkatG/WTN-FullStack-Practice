import React from 'react';
import {createRoot} from 'react-dom/client';
import {BrowserRouter,Routes,Route,Navigate} from 'react-router-dom';
import {AuthProvider,Protected,useAuth} from './auth';
import {Header,Footer} from './components';
import {Home,LoginPage,SearchPage} from './public-pages';
import {SeatsPage,CheckoutPage,TicketPage,TripsPage,NotificationsPage,ProfilePage} from './passenger-pages';
import {AdminPage} from './admin';
import './styles.css';
function App(){
  const {user}=useAuth();
  return <><Header/><Routes>
    <Route path="/" element={user?.role==='ADMIN'?<Navigate to="/admin" replace/>:<Home/>}/>
    <Route path="/search" element={<SearchPage/>}/><Route path="/trip/:id" element={<SeatsPage/>}/>
    <Route path="/login" element={<LoginPage key="login"/>}/><Route path="/register" element={<LoginPage key="register" register/>}/>
    <Route path="/checkout/:reference" element={<Protected role="PASSENGER"><CheckoutPage/></Protected>}/>
    <Route path="/ticket/:reference" element={<Protected><TicketPage/></Protected>}/>
    <Route path="/trips" element={<Protected role="PASSENGER"><TripsPage/></Protected>}/>
    <Route path="/notifications" element={<Protected role="PASSENGER"><NotificationsPage/></Protected>}/>
    <Route path="/profile" element={<Protected role="PASSENGER"><ProfilePage/></Protected>}/>
    <Route path="/admin" element={<Protected role="ADMIN"><AdminPage/></Protected>}/>
    <Route path="*" element={<Navigate to="/" replace/>}/>
  </Routes><Footer/></>;
}
createRoot(document.getElementById('root')).render(<BrowserRouter><AuthProvider><App/></AuthProvider></BrowserRouter>);
