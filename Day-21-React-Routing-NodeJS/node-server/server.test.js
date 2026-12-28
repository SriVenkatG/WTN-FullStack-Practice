import {test} from 'node:test';
import assert from 'node:assert/strict';
import {server} from './server.js';
test('GET students returns JSON and other paths return 404',async()=>{
 await new Promise(resolve=>server.listen(0,'127.0.0.1',resolve));
 try{
   const base='http://127.0.0.1:'+server.address().port;
   const response=await fetch(base+'/students');
   assert.equal(response.status,200);
   assert.equal((await response.json())[0].studentName,'Anu');
   assert.equal((await fetch(base+'/other')).status,404);
 }finally{await new Promise(resolve=>server.close(resolve))}
});
