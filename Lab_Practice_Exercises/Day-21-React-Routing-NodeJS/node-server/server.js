import http from 'node:http';
import {createReadStream} from 'node:fs';
import {fileURLToPath} from 'node:url';
import {pipeline} from 'node:stream';
export const server=http.createServer((req,res)=>{
 if(req.method!=='GET'||req.url!=='/students'){res.writeHead(404);res.end('Not found');return}
 const file=fileURLToPath(new URL('./students.json',import.meta.url));
 res.setHeader('Content-Type','application/json');
 // Buffer is used for byte data; a read stream sends the file in chunks.
 pipeline(createReadStream(file),res,error=>{if(error)console.error(error.message)});
});
if(process.argv[1]===fileURLToPath(import.meta.url))server.listen(3001,()=>console.log(Buffer.from('Student server: http://localhost:3001/students').toString()));
