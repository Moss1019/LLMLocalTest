# Groundwork

## Define models and initial interface
As a budgethelperpro user

I want a simple interface to save and read receipt data

So I can start keeping track of my expenses

### Description
The application needs to save receipt data, a receipt consists of a header (date and total price) and receipt lines, where each line consists of line data (product name and price). 

### What
A clear path from interface to the system to data storage, and models that represent the receipt data. At a minimum, an interface to perform basic crud operations such creating, reading and deleting. Updates are pushed by deleting existing records and adding them again.

### How
An empty receipt is created with the current date and total of 0. The user can then add receipt lines one by one. This means that the objects should be separated, no nesting. When displaying the information, receipts are displayed as a list of selectable items. Only when a receipt is selected, are the lines retrieved. This means that lines shouldn't be retrieved along with the receipt, it will be retrieved by ReceiptId afterwards.

### Technical info
OpResult, RestResult, Repository base class are already provided. 