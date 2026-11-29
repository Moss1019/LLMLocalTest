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

## Adding receipt lines
As a budgethelperpro user

I want to add additional receipt line to a receipt

So I can have a total amount on the receipt

### Description
The application needs to accept new receipt lines and add them to an existing receipt. Receipt lines have the receiptId set as a field. When a receipt line is added, the corresponding receipt's total should be updated. 

### What
Receipts and their lines are created separate from each other. A user will create a new receipt, and an empty receipt is created. Then, using the new receipt id, start adding receipt lines, one by one. As the receipt lines arrive, the owning receipt should be updated, (receipt.total += receiptLine.amount).

### How
A user application calls the Rest endpoint to add a receipt line. The line is saved. Upon successful storage, the receipt is updated to reflect the additional receipt. Receipt lines can arrive as a list of lines, so design the endpoint and methods to work with lists of lines.

### Technical info
Saving receipt and receipt lines should already be implemented by the previous story, this story is concerned with updating a receipt when a line is created.

# Receipt extraction

## Creating receipt and lines from a photo
As a budgethelperpro user

I want to send an image of a receipt to be extracted

So the process is automated

### Description
Automate the receipt creation process from a single photo of a receipt.

### What
A user application will send an image in base64. The image is then sent to a vision capable LLM to extract receipt lines. This means we need a prompt and a client to interact with the LLM. 

### How
Add an endpoint accept a base64 encoded image. The image is sent to Ollama, addressing an LLM called qwen3-vl:8b. The response should be a json output with the lines only. Based on this output, create a new receipt with a new ID, create the lines, and use the sum op line amounts as the total for the receipt. Also save a copy of the receipt image.

### Technical info
The vision capable model runs locally on http://localhost:11434. It accepts images in the OpenAI format.
