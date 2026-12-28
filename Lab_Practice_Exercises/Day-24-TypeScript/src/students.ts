interface Printable { details(): string; }
class Student implements Printable {
    constructor(public studentId: number, public studentName: string, public department: string, public marks: number) {}
    details(): string { return this.studentId + ' | ' + this.studentName + ' | ' + this.department + ' | ' + this.marks; }
    result(): string { return this.marks >= 35 ? 'Pass' : 'Fail'; }
}
class HonorsStudent extends Student {
    constructor(id:number,name:string,department:string,marks:number,public specialization:string) {
        super(id,name,department,marks);
    }
    details():string {return super.details()+' | '+this.specialization;}
}
function average(values:number[]):number {
    let total=0;
    for(const mark of values)total+=mark;
    return values.length?total/values.length:0;
}
const students:Student[]=[new Student(1,'Anu','CSE',85),new Student(2,'Ravi','ECE',30),new HonorsStudent(3,'Meena','CSE',91,'AI')];
const active:boolean=true;
let passCount:number=0;
for(const student of students){
    if(student.result()==='Pass')passCount++;
    console.log(student.details()+' | '+student.result());
}
console.log('Class active:',active,'Pass count:',passCount,'Average:',average(students.map(s=>s.marks)).toFixed(2));
