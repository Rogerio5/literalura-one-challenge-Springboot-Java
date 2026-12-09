import {defineConfig} from 'vite';
const proxy=Object.fromEntries(['/api/v1','/q'].map(path=>[path,{target:'http://127.0.0.1:8083',changeOrigin:false}]));
export default defineConfig({server:{host:'127.0.0.1',port:5174,strictPort:true,proxy},preview:{host:'127.0.0.1',port:4174,strictPort:true,proxy},build:{sourcemap:false},esbuild:{jsx:'automatic'}});
